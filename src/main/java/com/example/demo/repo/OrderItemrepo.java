package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;

public interface OrderItemrepo extends JpaRepository<OrderItem, Integer>{

	List<OrderItem> findByOrder(Order order);

	//Top Selling Products
	@Query("""
		    SELECT oi.productName, SUM(oi.quantity), SUM(oi.quantity * oi.unitPrice)
		    FROM OrderItem oi
		    JOIN oi.order o
		    WHERE o.paymentStatus = 'SUCCESS'
		    GROUP BY oi.productName
		    ORDER BY SUM(oi.quantity) DESC
		""")
		List<Object[]> topSellingProducts();

}
