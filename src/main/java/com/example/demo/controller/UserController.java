package com.example.demo.controller;

import java.security.Principal;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Address;
import com.example.demo.entity.User;
import com.example.demo.repo.Addressrepo;
import com.example.demo.service.Userservice;

@Controller
@RequestMapping("/user")
public class UserController {

    @Autowired
    private Userservice userservice;

    @Autowired
    private Addressrepo addressrepo;

   
    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {

        String username = principal.getName();
        User user = userservice.getUserByUsername(username);

        List<Address> addresses = addressrepo.findByUser(user);

        model.addAttribute("user", user);
        model.addAttribute("addresses", addresses);

        return "profile";
    }

   
    @PostMapping("/profile/update")
    public String updateProfile(
            @RequestParam String username,
            @RequestParam String phone,
            Principal principal) {

        User user = userservice.getUserByUsername(principal.getName());
        user.setUsername(username);
        user.setPhone(phone);

        userservice.save(user);

        return "redirect:/user/profile";
    }
}