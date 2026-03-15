package com.example.demo.controller;


import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.Review;
import com.example.demo.entity.User;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Categoryrepo;
import com.example.demo.repo.Orderrepo;
import com.example.demo.repo.Productrepo;
import com.example.demo.repo.Reviewrepo;
import com.example.demo.repo.Userrepo;
import com.example.demo.service.Categoryservice;
import com.example.demo.service.Productservice;
import com.example.demo.service.ReviewService;
import com.example.demo.service.Userservice;

@Controller
public class HomeController {

	@Autowired
    private Userrepo userrepo;

	@Autowired
	private Userservice userservice;
	
	@Autowired
	private Productservice productservice;
	
	@Autowired
	private Categoryservice categoryservice;

	@Autowired
	private Productrepo productrepo;
	
	@Autowired
	private Categoryrepo categoryrepo;
	
	@Autowired
	private Orderrepo orderrepo;
	
	@Autowired
	private ReviewService reviewService;
	
	@Autowired
	private Reviewrepo reviewrepo;
	
	@ModelAttribute
	public void customMiddleware(Principal principal,Model model)
	{
		if(principal!=null)
		{
			String username=principal.getName();
			model.addAttribute("username", username);
		}
	}


	@GetMapping("/home")
	public String home(@RequestParam(defaultValue = "0") int page,
	                   @RequestParam(required = false) String keyword,
	                   Model model) {

	    int pageSize = 9; // 9 products per page (3x3 grid clean UI)

	    Pageable pageable = PageRequest.of(page, pageSize);
	    Page<Product> productPage;

	    if (keyword != null && !keyword.isBlank()) {
	        productPage = productrepo
	                .findByActiveTrueAndCategoryActiveTrueAndNameContainingIgnoreCase(keyword, pageable);
	    } else {
	        productPage = productrepo
	                .findByActiveTrueAndCategoryActiveTrue(pageable);
	    }

	    model.addAttribute("products", productPage.getContent());
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", productPage.getTotalPages());
	    model.addAttribute("keyword", keyword);
	    model.addAttribute("selectedCategoryId", 0);
	    model.addAttribute("categories", categoryrepo.findAll());
	    model.addAttribute("totalItems", productPage.getTotalElements());

	    return "index";
	}


	
	@RequestMapping("/about")
	public String about()
	{
		return "about";
	}
	
	@RequestMapping("/register")
	public String register()
	{
		return "register";
	}
	
	@RequestMapping("/adduser")
	public String adduser(@ModelAttribute User user,
	                      RedirectAttributes redirectAttributes) {

	    if (userrepo.findByUsername(user.getUsername()) != null) {
	        redirectAttributes.addFlashAttribute("error", "❌ Username already exists");
	        return "redirect:/register";
	    }

	    if (userrepo.findByEmail(user.getEmail()) != null) {
	        redirectAttributes.addFlashAttribute("error", "❌ Email already exists");
	        return "redirect:/register";
	    }

	    userservice.register(user);
	    return "redirect:/login";
	}

	
	@RequestMapping("/login")
	public String login()
	{
		return "login";
	}
	
	@RequestMapping("/product/{id}")
	public String viewProductDetail(@PathVariable int id, Model model, RedirectAttributes redirectAttributes, Principal principal) 
	{
	    Product product = productservice.showProduct(id);
	    if (!product.isActive()) 
	    {
	        redirectAttributes.addFlashAttribute("error", "Product not available");
	        return "redirect:/home";
	    }
	    model.addAttribute("product", product);
	    
	    // LOAD REVIEWS
	    List<Review> reviews = reviewrepo.findByProductIdOrderByCreatedAtDesc(id);
	    model.addAttribute("reviews", reviews);

	    boolean canReview = false;

	    if (principal != null) {
	    	User user = userrepo.findByUsername(principal.getName());

	    	if (user == null) {
	    	    throw new ResourceNotFoundException("User not found");
	    	}

	        canReview = orderrepo.hasUserPurchasedProduct(user.getId(), id);
	    }

	    model.addAttribute("canReview", canReview);
	    

	    return "product_details";
	}
	
	@GetMapping("/category/{id}")
	public String productsByCategory(@PathVariable int id,
	                                 @RequestParam(defaultValue = "0") int page,
	                                 @RequestParam(required = false) String keyword,
	                                 Model model) {

	    int pageSize = 9;

	    Pageable pageable = PageRequest.of(page, pageSize);
	    Page<Product> productPage;

	    Category category = categoryservice.getCategoryById(id);

	    if (keyword != null && !keyword.isBlank()) {
	        productPage = productrepo
	                .findByCategoryIdAndNameContainingIgnoreCase(id, keyword, pageable);
	    } else {
	        productPage = productrepo
	                .findByCategoryIdAndActiveTrueAndCategoryActiveTrue(id, pageable);
	    }

	    model.addAttribute("category", category);
	    model.addAttribute("products", productPage.getContent());
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", productPage.getTotalPages());
	    model.addAttribute("categories", categoryrepo.findAll());
	    model.addAttribute("selectedCategoryId", id);
	    model.addAttribute("keyword", keyword);
	    model.addAttribute("totalItems", productPage.getTotalElements());

	    return "category-products";
	}
	
	@GetMapping("/categories")
	public String showCategories(Model model) {
	    model.addAttribute("categories", categoryservice.getAllCategories());
	    return "categories";
	}



	@PostMapping("/review/add")
	public String addReview(@RequestParam int productId,
	                        @RequestParam int rating,
	                        @RequestParam String comment,
	                        Principal principal,
	                        RedirectAttributes redirectAttributes) {

	    try {
	        reviewService.addReview(productId, principal.getName(), rating, comment);
	        redirectAttributes.addFlashAttribute("success", "Review added successfully");
	    } catch (Exception e) {
	        redirectAttributes.addFlashAttribute("error", e.getMessage());
	    }

	    return "redirect:/product/" + productId;
	}



}
