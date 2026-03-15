package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.demo.entity.ContactMessage;
import com.example.demo.service.ContactMessageService;

import jakarta.validation.Valid;

@Controller
public class ContactController {

    @Autowired
    private ContactMessageService contactservice;

    @GetMapping("/contact")
    public String contactPage(Model model) {
        model.addAttribute("contactMessage", new ContactMessage());
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(
            @Valid @ModelAttribute ContactMessage contactMessage,
            BindingResult result,
            Model model) {

        if (result.hasErrors()) {
            return "contact";
        }

        contactservice.save(contactMessage);

        model.addAttribute("success", "Message sent successfully!");
        model.addAttribute("contactMessage", new ContactMessage());

        return "contact";
    }
}
