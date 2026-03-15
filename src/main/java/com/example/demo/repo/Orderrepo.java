package com.example.demo.repo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.entity.Order;
import com.example.demo.entity.OrderStatus;
import com.example.demo.entity.User;

public interface Orderrepo extends JpaRepository<Order, Integer>{
	
	List<Order> findByUserId(int userId);

	// User side: order history
    List<Order> findByUserOrderByCreatedAtDesc(User user);

    // Admin side: all orders latest first
    List<Order> findAllByOrderByCreatedAtDesc();
 
    // User: latest order
    Order findTopByUserOrderByCreatedAtDesc(User user);
    
    @Query("SELECT o FROM Order o LEFT JOIN FETCH o.items i LEFT JOIN FETCH i.product WHERE o.id = :orderId AND o.user = :user")
    		Order findOrderDetails(@Param("orderId") int orderId, @Param("user") User user);

 // Total orders
    long count();

    // Total revenue (only success orders)
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.paymentStatus = 'SUCCESS'")
    BigDecimal getTotalRevenue();

    // Count by status
    long countByStatus(OrderStatus status);
    
    
    //Sales Summary Query
    
    @Query("SELECT COUNT(o) FROM Order o")
    long totalOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'DELIVERED'")
    long deliveredOrders();

    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = 'CANCELLED'")
    long cancelledOrders();

    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.paymentStatus = 'SUCCESS' AND DATE(o.createdAt) = CURRENT_DATE")
    BigDecimal todayRevenue();


    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.paymentStatus = 'SUCCESS' AND MONTH(o.createdAt) = MONTH(CURRENT_DATE) AND YEAR(o.createdAt) = YEAR(CURRENT_DATE)")
    BigDecimal monthlyRevenue();
    
    //Data Range Report
    @Query("SELECT COUNT(o), COALESCE(SUM(o.totalAmount),0) FROM Order o WHERE o.paymentStatus = 'SUCCESS' AND o.createdAt BETWEEN :start AND :end")
    Object[] salesBetween(@Param("start") LocalDateTime start,
                          @Param("end") LocalDateTime end);

    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> orderStatusReport();

    
    @Query(" SELECT COUNT(o) > 0  FROM Order o JOIN o.items i  WHERE o.user.id = :userId AND i.product.id = :productId AND o.status = 'DELIVERED' AND o.paymentStatus = 'SUCCESS'")
    	boolean hasUserPurchasedProduct(@Param("userId") int userId,
    	                                 @Param("productId") int productId);
    Order findByRazorpayOrderId(String razorpayOrderId);


}
