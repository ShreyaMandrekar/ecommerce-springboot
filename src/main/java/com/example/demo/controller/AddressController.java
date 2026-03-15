package com.example.demo.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.example.demo.entity.Address;
import com.example.demo.entity.User;
import com.example.demo.repo.Userrepo;
import com.example.demo.service.AddressService;

@Controller
@RequestMapping("/addresses")
public class AddressController {

    @Autowired
    private AddressService addressService;

    @Autowired
    private Userrepo userrepo;

    private User getUser(Principal principal) {
        return userrepo.findByUsername(principal.getName());
    }

    
    @GetMapping
    public String list(Model model, Principal principal) {
        User user = getUser(principal);
        model.addAttribute("addresses", addressService.getUserAddresses(user));
        return "address_list";
    }

  
    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("address", new Address());
        return "address_form";
    }

   
    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable int id, Model model, Principal principal) {
        User user = getUser(principal);
        Address address = addressService.getAddressForUser(id, user);
        model.addAttribute("address", address);
        return "address_form";
    }

    
    @PostMapping("/save")
    public String save(@ModelAttribute Address address, Principal principal) {
        User user = getUser(principal);
        addressService.save(address, user);
        return "redirect:/addresses";
    }

    
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id, Principal principal) {
        User user = getUser(principal);
        addressService.delete(id, user);
        return "redirect:/addresses";
    }
}