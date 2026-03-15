package com.example.demo.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.example.demo.entity.Category;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.repo.Userrepo;
import com.example.demo.service.AdminDashboardService;
import com.example.demo.service.Categoryservice;
import com.example.demo.service.ContactMessageService;
import com.example.demo.service.Orderservice;
import com.example.demo.service.Productservice;
import com.example.demo.service.ReportService;
import com.example.demo.service.Userservice;

import jakarta.validation.Valid;

@Controller

public class AdminController {

	@Autowired
    private Userrepo userrepo;

	@Autowired
	private Userservice userservice;
	
	@Autowired
	private Productservice productservice;
	
	@Autowired
	private Categoryservice categoryservice;

	@Autowired
	private AdminDashboardService dashboardService;

	@Autowired
	private Orderservice orderservice;
	
	@Autowired
	private ReportService reportService;
	
	@Autowired
	private ContactMessageService contactService;
	
	  @RequestMapping("/admin/dashboard")
	  public String dashboard(Model model) {

	      model.addAttribute("totalOrders", dashboardService.getTotalOrders());
	      model.addAttribute("totalRevenue", dashboardService.getTotalRevenue());
	      model.addAttribute("totalUsers", dashboardService.getTotalUsers());
	      model.addAttribute("totalProducts", dashboardService.getTotalProducts());

	      model.addAttribute("pendingOrders", dashboardService.getPendingOrders());
	      model.addAttribute("deliveredOrders", dashboardService.getDeliveredOrders());

	      return "admin/dashboard";
	  }
	  
	  
	@RequestMapping("/admin/products")
	public String adminProducts(Model model) {
	    model.addAttribute("products", productservice.getAllProductsForAdmin());
	    return "admin/products";
	}

	
	@GetMapping("/admin/product/add")
	public String addProductForm(Model model) {
	    model.addAttribute("product", new Product());
	    model.addAttribute("categories", categoryservice.getActiveCategories());
	    return "admin/add-product";
	}


	
	@PostMapping("/admin/product/add")
	public String addProduct( @Valid @ModelAttribute Product product, @RequestParam("categoryId") int categoryId,
	                         @RequestParam("pimage") MultipartFile file)
	        throws IOException {

	    if (file.isEmpty()) {
	        throw new RuntimeException("Image is required");
	    }
	    
	    Category category = categoryservice.getCategoryById(categoryId);
	    product.setCategory(category);

	    String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

	    Path uploadPath = Paths.get("uploads/products");
	    Files.createDirectories(uploadPath);

	    Path filePath = uploadPath.resolve(fileName);
	    Files.copy(file.getInputStream(), filePath);

	    product.setImage(fileName);
	    productservice.addProduct(product);

	    return "redirect:/admin/products";
	}

	
	@RequestMapping("/admin/product/edit/{id}")
	public String editProduct(@PathVariable int id, Model model) {

	    Product product = productservice.showProduct(id);

	    model.addAttribute("product", product);
	    model.addAttribute("categories", categoryservice.getActiveCategories());

	    return "admin/edit_product";
	}

	
	@PostMapping("/admin/product/update")
	public String updateProduct(@ModelAttribute Product product,
	                            @RequestParam("categoryId") int categoryId,
	                            @RequestParam("pimage") MultipartFile file)
	        throws IOException {

	    Category category = categoryservice.getCategoryById(categoryId);
	    product.setCategory(category);

	    productservice.updateProductWithImage(product, file);

	    return "redirect:/admin/products";
	}
	

	@RequestMapping("/admin/product/delete/{id}")
	public String deleteProduct(@PathVariable int id) {
	    productservice.deleteProductById(id);
	    return "redirect:/admin/products";
	}

	  
	  @PostMapping("/admin/product/toggle/{id}")
	  public String toggleProduct(@PathVariable int id) {
	      productservice.toggleProductStatus(id);
	      return "redirect:/admin/products";
	  }
	  

	  @RequestMapping("/admin/users")
	    public String users(Model model) {
		  model.addAttribute("users", userrepo.findByStatusNot("DEACTIVATED"));
	        return "admin/users";
	  }
	  
	  @PostMapping("/admin/user/block/{id}")
	  public String blockUser(@PathVariable int id) {
	      User user = userrepo.findById(id).orElseThrow();

	      if (user.getRole().equals("ROLE_ADMIN")) {
	          return "redirect:/admin/users";
	      }

	      user.setStatus("BLOCKED");
	      userrepo.save(user);
	      return "redirect:/admin/users";
	  }
	  
	  @PostMapping("/admin/user/unblock/{id}")
	  public String unblockUser(@PathVariable int id) {
	      User user = userrepo.findById(id).orElseThrow();

	      user.setStatus("ACTIVE");
	      userrepo.save(user);
	      return "redirect:/admin/users";
	  }

	  @PostMapping("/admin/user/deactivate/{id}")
	  public String deactivateUser(@PathVariable int id) {
	      User user = userrepo.findById(id).orElseThrow();

	      if (user.getRole().equals("ROLE_ADMIN")) {
	          return "redirect:/admin/users";
	      }

	      user.setStatus("DEACTIVATED");
	      userrepo.save(user);
	      return "redirect:/admin/users";
	  }


	  @PostMapping("/admin/user/toggle/{id}")
	  public String toggleUser(@PathVariable int id) {
	      userservice.toggleUserStatus(id);
	      return "redirect:/admin/users";
	  }

	  @GetMapping("/admin/orders/user/{id}")
	  public String userOrders(@PathVariable int id, Model model)
	  {
	      model.addAttribute("orders", orderservice.getOrdersByUserId(id));
	      return "admin/orders";
	  }
	  
	  @GetMapping("/admin/reports")
	  public String reports(Model model) {

	      model.addAttribute("summary", reportService.salesSummary());
	      model.addAttribute("topProducts", reportService.topSellingProducts());
	      model.addAttribute("statusReport", reportService.orderStatusReport());

	      return "admin/reports";
	  }

	  @GetMapping("/admin/contact-messages")
	  public String contactMessages(Model model) {
	      model.addAttribute("messages", contactService.getAll());
	      return "admin/contact_messages";
	  }

	  @PostMapping("/admin/contact/resolve/{id}")
	  public String resolveMessage(@PathVariable int id) {
	      contactService.markResolved(id);
	      return "redirect:/admin/contact-messages";
	  }

}
