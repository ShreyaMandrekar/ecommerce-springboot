package com.example.demo.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.service.Orderservice;

@Controller
@RequestMapping("/admin/orders")
public class AdminOrderController {

    @Autowired
    private Orderservice orderservice;

    @GetMapping
    public String allOrders(Model model) {
        model.addAttribute("orders", orderservice.getAllOrders());
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/orders";
    }

    
    @GetMapping("/{id}")
    public String viewOrderDetails(@PathVariable int id, Model model) {

        Order order = orderservice.getOrderById(id);

        model.addAttribute("order", order);
        return "admin/order_details";
    }


    @PostMapping("/{id}/status")
    public String updateOrderStatus( @PathVariable int id,@RequestParam("status") OrderStatus status) {

        orderservice.updateOrderStatus(id, status);
        return "redirect:/admin/orders";
    }
}