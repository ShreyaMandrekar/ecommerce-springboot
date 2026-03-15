package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Category;
import com.example.demo.service.Categoryservice;

@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    @Autowired
    private Categoryservice categoryservice;

    @GetMapping
    public String categories(Model model) {
        model.addAttribute("categories", categoryservice.getAllCategories());
        model.addAttribute("category", new Category());
        return "admin/categories";
    }

    @PostMapping("/add")
    public String addCategory(@ModelAttribute Category category) {
        category.setActive(true);
        categoryservice.save(category);
        return "redirect:/admin/categories";
    }

    @PostMapping("/toggle/{id}")
    public String toggleCategory(@PathVariable int id) {

        Category category = categoryservice.getCategoryById(id);
        category.setActive(!category.isActive());
        categoryservice.save(category);

        return "redirect:/admin/categories";
    }
}
