package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.example.demo.service.Cartservice;
import com.example.demo.service.Categoryservice;

@ControllerAdvice
public class MainController {

	@Autowired
	private Cartservice cartservice;
	
	
	@Autowired
	private Categoryservice categoryservice;
	
	@ModelAttribute
	public void addCartCount(Model model,Principal principal)
	{
		if(principal !=null)
		{
			int count=cartservice.getCartCount(principal.getName());
			model.addAttribute("cartCount", count);
		}
	}
	
	    @ModelAttribute
	    public void addUserDetails(Principal principal, Model model) {
	        if (principal != null) {
	            model.addAttribute("username", principal.getName());
	        }
	    }
	    

		@ModelAttribute
		public void loadCategories(Model model) {
		    model.addAttribute("categories", categoryservice.getActiveCategories());
		}

	}


