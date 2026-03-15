package com.example.demo.controller;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Address;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.PaymentStatus;
import com.example.demo.entity.User;
import com.example.demo.repo.Orderrepo;
import com.example.demo.repo.Userrepo;
import com.example.demo.service.AddressService;
import com.example.demo.service.Cartservice;
import com.example.demo.service.Orderservice;
import com.razorpay.RazorpayClient;
import com.razorpay.Utils;




@Controller
@RequestMapping("/order")
public class OrderController {

	@Autowired
	private Orderrepo orderrepo;
	
    @Autowired
    private Orderservice orderservice;
    
    @Autowired
    private Cartservice cartservice;
    
    @Autowired
    private AddressService addressService;

    @Autowired
    private Userrepo userrepo;
    
    @Autowired
    private RazorpayClient razorpayClient;

    @Value("${razorpay.key.id}")
    private String razorpayKeyId;

    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    
    private User getUser(Principal principal) {
        return userrepo.findByUsername(principal.getName());
    }
  
    @PostMapping("/place")
    public String placeOrder(
            @RequestParam("addressId") int addressId,
            @RequestParam("paymentMode") String paymentMode,
            Principal principal,
            RedirectAttributes redirectAttributes,
            Model model) {

        String username = principal.getName();

        try {

            if ("COD".equals(paymentMode)) {

                Order order = orderservice.placeOrder(username, addressId);
                return "redirect:/order/success/" + order.getId();

            } else if ("ONLINE".equals(paymentMode)) {

                model.addAttribute("addressId", addressId);
                return "payment_page";   // we will create this

            }

        } catch (RuntimeException e) {
        	   e.printStackTrace(); 
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/cart";
        }

        return "redirect:/cart";
    }

  
    @GetMapping("/my-orders")
    public String myOrders(Principal principal, Model model) {

        List<Order> orders = orderservice.getUserOrders(principal.getName());
        model.addAttribute("orders", orders);

        return "my_orders";
    }
    
        
    @GetMapping("/checkout")
    public String checkoutPage(Principal principal, Model model) {

    	User user = getUser(principal);
        List<Address> addresses = addressService.getUserAddresses(user);

        if (addresses.isEmpty()) {
        	return "redirect:/addresses/add";
        }

        model.addAttribute("addresses", addresses);
        return "checkout";
    }
    
    @GetMapping("/details/{orderId}")
    public String orderDetails(@PathVariable int orderId,
                               Principal principal,
                               Model model) {

        Order order = orderservice.getOrderDetails(principal.getName(), orderId);
        model.addAttribute("order", order);

        return "order_details";
    }


    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(
            @PathVariable int orderId,
            Principal principal,
            RedirectAttributes redirectAttributes) {

        try {
            orderservice.cancelOrder(orderId, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Order cancelled successfully");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/order/my-orders";
    }

    @GetMapping("/success/{orderId}")
    public String orderSuccess(@PathVariable int orderId,
                               Principal principal,
                               Model model) {

        Order order = orderservice.getOrderDetails(principal.getName(), orderId);
        model.addAttribute("order", order);

        return "order_success";
    }
    
    
    @PostMapping("/create-razorpay-order")
    @ResponseBody
    public Map<String, Object> createRazorpayOrder(
            @RequestParam("addressId") int addressId,
            Principal principal) throws Exception {

        String username = principal.getName();

        BigDecimal amount = cartservice.getTotalAmount(username);
        int amountInPaise = amount.multiply(BigDecimal.valueOf(100)).intValue();

        
        JSONObject options = new JSONObject();
        options.put("amount", amountInPaise);
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        com.razorpay.Order razorpayOrder = razorpayClient.orders.create(options);

        String razorpayOrderId = razorpayOrder.get("id");

        
        orderservice.placeOnlineOrder(
                username,
                addressId,
                razorpayOrderId,
                null,
                null
        );

        Map<String, Object> response = new HashMap<>();
        response.put("orderId", razorpayOrderId);
        response.put("amount", amountInPaise);
        response.put("key", razorpayKeyId);

        return response;
    }

    
    @PostMapping("/verify-payment")
    @ResponseBody
    public String verifyPayment(@RequestBody Map<String, String> payload,
                                Principal principal) throws Exception {

        String razorpayOrderId = payload.get("razorpayOrderId");
        String razorpayPaymentId = payload.get("razorpayPaymentId");
        String razorpaySignature = payload.get("razorpaySignature");
        String addressIdStr = payload.get("addressId");

        if (razorpayOrderId == null || razorpayPaymentId == null
                || razorpaySignature == null || addressIdStr == null) {
            throw new RuntimeException("Invalid payment payload");
        }

        int addressId = Integer.parseInt(addressIdStr);

        JSONObject attributes = new JSONObject();
        attributes.put("razorpay_order_id", razorpayOrderId);
        attributes.put("razorpay_payment_id", razorpayPaymentId);
        attributes.put("razorpay_signature", razorpaySignature);

        boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayKeySecret);


        if (!isValid) {
            throw new RuntimeException("Payment verification failed");
        }

        Order order = orderservice.confirmOnlinePayment(
                razorpayOrderId,
                razorpayPaymentId,
                razorpaySignature
        );

        return "/order/success/" + order.getId();

    }

    @PostMapping("/payment-failed")
    @ResponseBody
    public String paymentFailed(@RequestBody Map<String, String> request) {

        String razorpayOrderId = request.get("razorpayOrderId");

        Order order = orderrepo.findByRazorpayOrderId(razorpayOrderId);

        if (order != null) {
            order.setPaymentStatus(PaymentStatus.FAILED);
            order.setStatus(OrderStatus.CREATED);
            orderrepo.save(order);
        }

        return "payment-failed";
    }
    
    @GetMapping("/payment-failed-page")
    public String paymentFailedPage() {
        return "payment-failed-page";
    }

}