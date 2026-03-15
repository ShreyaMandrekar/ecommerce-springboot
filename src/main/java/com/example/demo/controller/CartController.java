package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.service.Cartservice;

@Controller
public class CartController {

	 @Autowired
	    private Cartservice cartservice;


	    @RequestMapping("/add-to-cart/{id}")
	    public String addToCart(@PathVariable int id, Principal principal) {

	        cartservice.addToCart(id, principal.getName());
	        return "redirect:/cart";
	    }


	    @RequestMapping("/cart")
	    public String viewCart(Model model, Principal principal) {

	        if (principal == null) {
	            return "redirect:/login";
	        }

	        model.addAttribute(
	                "cartItems",
	                cartservice.getUserCartItems(principal.getName())
	        );

	        model.addAttribute(
	                "totalAmount",
	                cartservice.getTotalAmount(principal.getName())
	        );
	        
	        model.addAttribute(
	                "totalSavings",
	                cartservice.getTotalSavings(principal.getName())
	        );


	        return "cart";
	    }


	    @PostMapping("/cart/update")
	    @ResponseBody
	    public void updateCart(
	            @RequestParam int id,
	            @RequestParam int quantity,
	            Principal principal) {

	        if (principal == null) {
	            throw new RuntimeException("Unauthorized");
	        }

	        cartservice.updateQuantity(id, quantity);
	    }


	    @RequestMapping("/cart/remove/{id}")
	    public String removeCartItem(@PathVariable int id, Principal principal) {

	        if (principal == null) {
	            return "redirect:/login";
	        }

	        cartservice.removeItem(id);
	        return "redirect:/cart";
	    }
	    
	    @PostMapping("/cart/buy-now")
	    public String buyNow(@RequestParam int productId,
	                         Principal principal,
	                         RedirectAttributes redirectAttributes) {
	        try {
	            cartservice.addToCart(productId, principal.getName());
	            return "redirect:/order/checkout";
	        } catch (RuntimeException e) {
	            redirectAttributes.addFlashAttribute("error", e.getMessage());
	            return "redirect:/product/" + productId;
	        }
	    }

	}