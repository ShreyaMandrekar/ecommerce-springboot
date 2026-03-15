package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import com.example.demo.entity.Address;
import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.PaymentMode;
import com.example.demo.entity.PaymentStatus;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UnauthorizedException;
import com.example.demo.repo.Addressrepo;
import com.example.demo.repo.CartItemrepo;
import com.example.demo.repo.Cartrepo;

import com.example.demo.repo.Orderrepo;
import com.example.demo.repo.Productrepo;
import com.example.demo.repo.Userrepo;
import com.razorpay.Utils;

import jakarta.transaction.Transactional;

@Service
@Transactional
public class Orderservice {
	@Autowired
    private Cartrepo cartrepo;

    @Autowired
    private Orderrepo orderrepo;

    @Autowired
    private CartItemrepo cartItemrepo;

    @Autowired
    private Productrepo productrepo;

    @Autowired
    private Userrepo userrepo;

    @Autowired
    private Addressrepo addressrepo;
    
    @Autowired
    private EmailService emailService;

    @Value("${razorpay.key.secret}")
    private String razorpaySecret;


    public Order placeOrder(String username, int addressId) {

        User user = userrepo.findByUsername(username);
        if (user == null)  throw new ResourceNotFoundException("User not found");

        Address address = addressrepo.findById(addressId)
        		.orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getUser().getId() != user.getId()) {
        	throw new UnauthorizedException("Address does not belong to user");
        }

        Cart cart = cartrepo.findByUser(user);
        if (cart == null) throw new BusinessException("Cart is empty");

        List<CartItem> cartItems = cartItemrepo.findByCart(cart);
        if (cartItems.isEmpty()) throw new BusinessException("Cart is empty");

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setPaymentMode(PaymentMode.COD);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.CONFIRMED);



        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            if (!product.isActive()) {
            	throw new BusinessException("Product is inactive: " + product.getName());
            }

            if (cartItem.getQuantity() > product.getStock()) {
            	throw new BusinessException("Insufficient stock for product: " + product.getName());

            }

            BigDecimal price = product.getPrice();

            BigDecimal discountAmount = price
                    .multiply(BigDecimal.valueOf(product.getDiscount()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal finalPrice = price.subtract(discountAmount);

            OrderItem orderItem = new OrderItem();
            
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(finalPrice);

            order.addItem(orderItem);


            totalAmount = totalAmount.add(
                    finalPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );

            product.setStock(product.getStock() - cartItem.getQuantity());
            productrepo.save(product);
        }

        order.setTotalAmount(totalAmount);
        Order savedOrder = orderrepo.save(order);
        sendOrderPlacedEmail(savedOrder);
        cartItemrepo.deleteAll(cartItems);
        return savedOrder;

    }

    @Transactional
    public Order placeOnlineOrder(String username,
                                  int addressId,
                                  String razorpayOrderId,
                                  String razorpayPaymentId,
                                  String razorpaySignature) {

        User user = userrepo.findByUsername(username);
        if (user == null)
            throw new ResourceNotFoundException("User not found");

        Address address = addressrepo.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found"));

        if (address.getUser().getId() != user.getId()) {
            throw new UnauthorizedException("Address does not belong to user");
        }

        Cart cart = cartrepo.findByUser(user);
        if (cart == null)
            throw new BusinessException("Cart is empty");

        List<CartItem> cartItems = cartItemrepo.findByCart(cart);
        if (cartItems.isEmpty())
            throw new BusinessException("Cart is empty");

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);

        order.setPaymentMode(PaymentMode.ONLINE);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setStatus(OrderStatus.CREATED);

        order.setRazorpayOrderId(razorpayOrderId);
        order.setRazorpayPaymentId(razorpayPaymentId);
        order.setRazorpaySignature(razorpaySignature);

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cartItems) {

            Product product = cartItem.getProduct();

            if (!product.isActive())
                throw new BusinessException("Product inactive: " + product.getName());

            if (cartItem.getQuantity() > product.getStock())
                throw new BusinessException("Insufficient stock: " + product.getName());

            BigDecimal price = product.getPrice();

            BigDecimal discountAmount = price
                    .multiply(BigDecimal.valueOf(product.getDiscount()))
                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

            BigDecimal finalPrice = price.subtract(discountAmount);

            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(finalPrice);

            order.addItem(orderItem);

            totalAmount = totalAmount.add(
                    finalPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()))
            );
        }

        order.setTotalAmount(totalAmount);

        Order savedOrder = orderrepo.save(order);

        return savedOrder;
    }

		
		@Transactional
		public Order confirmOnlinePayment(String razorpayOrderId,
		                                  String razorpayPaymentId,
		                                  String razorpaySignature) {

		    Order order = orderrepo.findByRazorpayOrderId(razorpayOrderId);

		    if (order == null)
		        throw new ResourceNotFoundException("Order not found");

		    if (order.getPaymentStatus() == PaymentStatus.SUCCESS)
		        throw new BusinessException("Payment already confirmed");

		    try {
		        String generatedSignature = 
		            Utils.getHash(razorpayOrderId + "|" + razorpayPaymentId, razorpaySecret);

		        if (!generatedSignature.equals(razorpaySignature)) {
		            order.setPaymentStatus(PaymentStatus.FAILED);
		            orderrepo.save(order);
		            throw new BusinessException("Invalid payment signature");
		        }

		    } catch (Exception e) {
		        throw new BusinessException("Payment verification failed");
		    }


		    order.setRazorpayPaymentId(razorpayPaymentId);
		    order.setRazorpaySignature(razorpaySignature);

		    order.setPaymentStatus(PaymentStatus.SUCCESS);
		    order.setPaymentVerified(true); 
		    order.setStatus(OrderStatus.CONFIRMED);

		    for (OrderItem item : order.getItems()) {
		        Product product = item.getProduct();
		        product.setStock(product.getStock() - item.getQuantity());
		        productrepo.save(product);
		    }

		    Cart cart = cartrepo.findByUser(order.getUser());
		    if (cart != null) {
		        List<CartItem> items = cartItemrepo.findByCart(cart);
		        cartItemrepo.deleteAll(items);
		    }

		    orderrepo.save(order);


		    sendOrderPlacedEmail(order);

		    return order;
		}

		
		public Order findByRazorpayOrderId(String razorpayOrderId) {
		    return orderrepo.findByRazorpayOrderId(razorpayOrderId);
		}

		
		
    public List<Order> getUserOrders(String username) {
        User user = userrepo.findByUsername(username);
        if (user == null)  throw new ResourceNotFoundException("User not found");
        return orderrepo.findByUserOrderByCreatedAtDesc(user);
    }

   
    public void updateOrderStatus(int orderId, OrderStatus newStatus) {

        Order order = getOrderById(orderId);
        OrderStatus current = order.getStatus();

      
        if (!isValidStatusTransition(current, newStatus)) {
            throw new BusinessException(
                "Invalid status transition: " + current + " → " + newStatus
            );
        }

      
        if (newStatus == OrderStatus.DELIVERED) {

            if (order.getDeliveredAt() == null) {
                order.setDeliveredAt(LocalDateTime.now());
            }

           
            if (order.getPaymentMode() == PaymentMode.COD) {
                order.setPaymentStatus(PaymentStatus.SUCCESS);
                order.setPaymentVerified(true);
            }
        }

        order.setStatus(newStatus);

        orderrepo.save(order);

        if (newStatus == OrderStatus.DELIVERED) {
            sendOrderDeliveredEmail(order);
        }
    }



    public List<Order> getAllOrders() {
        return orderrepo.findAllByOrderByCreatedAtDesc();
    }

    public Order getOrderDetails(String username, int orderId) {

        User user = userrepo.findByUsername(username);
        if (user == null) {
        	throw new ResourceNotFoundException("User not found");

        }

        Order order = orderrepo.findOrderDetails(orderId, user);
        if (order == null) {
        	throw new ResourceNotFoundException("Order not found");

        }

        return order;
    }
    
    public Order getOrderById(int id) {
        return orderrepo.findById(id)
        		.orElseThrow(() -> new ResourceNotFoundException("Order not found"));
    }

    
    public List<Order> getOrdersByUserId(int userId) {
        return orderrepo.findByUserId(userId);
    }

    
    @Transactional
    public void cancelOrder(int orderId, String username) {

        Order order = orderrepo.findById(orderId)
        		.orElseThrow(() -> new ResourceNotFoundException("Order not found"));


        if (!order.getUser().getUsername().equals(username)) {
        	throw new UnauthorizedException("You cannot cancel this order");

        }

        if (order.getStatus() == OrderStatus.DELIVERED ||
            order.getStatus() == OrderStatus.CANCELLED) {
        	throw new BusinessException("Order cannot be cancelled");

        }

        for (OrderItem item : order.getItems()) {
            Product product = item.getProduct();
            product.setStock(product.getStock() + item.getQuantity());
            productrepo.save(product);
        }


        order.setStatus(OrderStatus.CANCELLED);
        orderrepo.save(order);
        sendOrderCancelledEmail(order);

    }

    
    private void sendOrderPlacedEmail(Order order) {

        String to = order.getUser().getEmail();
        String subject = "Order Confirmation - #" + order.getId();

        Context context = new Context();
        context.setVariable("username", order.getUser().getUsername());
        context.setVariable("orderId", order.getId());
        context.setVariable("items", order.getItems());
        context.setVariable("totalAmount", order.getTotalAmount());
        context.setVariable("paymentMode", order.getPaymentMode());
        context.setVariable("status", order.getStatus());

        emailService.sendTemplateEmail(
                to,
                subject,
                "email/order-placed",
                context
        );
    }

    
    
    private void sendOrderDeliveredEmail(Order order) {

        String to = order.getUser().getEmail();
        String subject = "Order Delivered - #" + order.getId();

        Context context = new Context();
        context.setVariable("username", order.getUser().getUsername());
        context.setVariable("orderId", order.getId());
        context.setVariable("items", order.getItems());
        context.setVariable("totalAmount", order.getTotalAmount());

        if (order.getDeliveredAt() != null) {
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
            String formattedDate = order.getDeliveredAt().format(formatter);
            context.setVariable("deliveredDate", formattedDate);
        } else {
            context.setVariable("deliveredDate", "Recently");
        }

        emailService.sendTemplateEmail(
                to,
                subject,
                "email/order-delivered",
                context
        );
    }



    
    private void sendOrderCancelledEmail(Order order) {

        String to = order.getUser().getEmail();
        String subject = "Order Cancelled - #" + order.getId();

        Context context = new Context();
        context.setVariable("username", order.getUser().getUsername());
        context.setVariable("orderId", order.getId());
        context.setVariable("items", order.getItems());

        emailService.sendTemplateEmail(
                to,
                subject,
                "email/order-cancelled",
                context
        );
    }



    
    
    private boolean isValidStatusTransition(OrderStatus current, OrderStatus next) {

        if (current == OrderStatus.CREATED) {
            return next == OrderStatus.CONFIRMED || next == OrderStatus.CANCELLED;
        }

        if (current == OrderStatus.CONFIRMED) {
            return next == OrderStatus.SHIPPED || next == OrderStatus.CANCELLED;
        }

        if (current == OrderStatus.SHIPPED) {
            return next == OrderStatus.DELIVERED;
        }

        return false;
    }


}
