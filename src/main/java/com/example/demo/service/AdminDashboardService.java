package com.example.demo.service;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.OrderStatus;
import com.example.demo.repo.Orderrepo;
import com.example.demo.repo.Productrepo;
import com.example.demo.repo.Userrepo;

@Service
public class AdminDashboardService {

    @Autowired
    private Orderrepo orderrepo;

    @Autowired
    private Userrepo userrepo;

    @Autowired
    private Productrepo productrepo;

    public long getTotalOrders() {
        return orderrepo.count();
    }

    public BigDecimal getTotalRevenue() {
        return orderrepo.getTotalRevenue();
    }

    public long getTotalUsers() {
        return userrepo.count();
    }

    public long getTotalProducts() {
        return productrepo.count();
    }

    public long getPendingOrders() {
        return orderrepo.countByStatus(OrderStatus.CREATED);
    }

    public long getDeliveredOrders() {
        return orderrepo.countByStatus(OrderStatus.DELIVERED);
    }
}
