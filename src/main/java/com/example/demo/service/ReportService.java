package com.example.demo.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.repo.OrderItemrepo;
import com.example.demo.repo.Orderrepo;

@Service
public class ReportService {

    @Autowired
    private Orderrepo orderrepo;

    @Autowired
    private OrderItemrepo orderItemrepo;

    public Map<String, Object> salesSummary() {
        Map<String, Object> map = new HashMap<>();

        map.put("totalOrders", orderrepo.totalOrders());
        map.put("deliveredOrders", orderrepo.deliveredOrders());
        map.put("cancelledOrders", orderrepo.cancelledOrders());
        map.put("todayRevenue", orderrepo.todayRevenue());
        map.put("monthlyRevenue", orderrepo.monthlyRevenue());

        return map;
    }

    public List<Object[]> topSellingProducts() {
        return orderItemrepo.topSellingProducts();
    }

    public List<Object[]> orderStatusReport() {
        return orderrepo.orderStatusReport();
    }
}
