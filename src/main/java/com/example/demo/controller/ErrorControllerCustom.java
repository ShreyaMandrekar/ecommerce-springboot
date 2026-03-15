package com.example.demo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ErrorControllerCustom {

    @GetMapping("/error/403")
    public String accessDenied(Model model) {
        model.addAttribute("errorTitle", "Forbidden");
        model.addAttribute("errorMessage", "You do not have permission to access this page.");
        model.addAttribute("statusCode", 403);
        return "error/error";
    }
}
