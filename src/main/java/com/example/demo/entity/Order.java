package com.example.demo.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Order {

	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int id;

	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "user_id", nullable = false)
	    private User user;

	    @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "address_id", nullable = false)
	    private Address address;

	    @Column(nullable = false)
	    private BigDecimal totalAmount;

	    @CreationTimestamp
	    @Column(nullable = false, updatable = false)
	    private LocalDateTime createdAt;
	    
	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private PaymentMode paymentMode;

	    @Enumerated(EnumType.STRING)
	    @Column(nullable = false)
	    private PaymentStatus paymentStatus;

	    @Enumerated(EnumType.STRING)
	    private OrderStatus status;

	    @Column(name = "delivered_at")
	    private LocalDateTime deliveredAt;
	    
	    @Column(name = "razorpay_order_id", unique = true)
	    private String razorpayOrderId;

	    @Column(name = "razorpay_payment_id")
	    private String razorpayPaymentId;

	    @Column(name = "razorpay_signature")
	    private String razorpaySignature;

	    @Column(nullable = false)
	    private boolean paymentVerified = false;

		@OneToMany( mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	    private List<OrderItem> items = new ArrayList<>();
	    
	    public void addItem(OrderItem item) {
	        items.add(item);
	        item.setOrder(this);
	    }


		public Order() {
			super();
			// TODO Auto-generated constructor stub
		}

		public Order(int id, User user, Address address, BigDecimal totalAmount, LocalDateTime createdAt,
				PaymentMode paymentMode, PaymentStatus paymentStatus, OrderStatus status, List<OrderItem> items) {
			super();
			this.id = id;
			this.user = user;
			this.address = address;
			this.totalAmount = totalAmount;
			this.createdAt = createdAt;
			this.paymentMode = paymentMode;
			this.paymentStatus = paymentStatus;
			this.status = status;
			this.items = items;
		}

		public Order(User user, Address address, BigDecimal totalAmount, LocalDateTime createdAt,
				PaymentMode paymentMode, PaymentStatus paymentStatus, OrderStatus status, List<OrderItem> items) {
			super();
			this.user = user;
			this.address = address;
			this.totalAmount = totalAmount;
			this.createdAt = createdAt;
			this.paymentMode = paymentMode;
			this.paymentStatus = paymentStatus;
			this.status = status;
			this.items = items;
		}

		public int getId() {
			return id;
		}

		public void setId(int id) {
			this.id = id;
		}

		public User getUser() {
			return user;
		}

		public void setUser(User user) {
			this.user = user;
		}

		public Address getAddress() {
			return address;
		}

		public void setAddress(Address address) {
			this.address = address;
		}

		public BigDecimal getTotalAmount() {
			return totalAmount;
		}

		public void setTotalAmount(BigDecimal totalAmount) {
			this.totalAmount = totalAmount;
		}

		public LocalDateTime getCreatedAt() {
			return createdAt;
		}

		public void setCreatedAt(LocalDateTime createdAt) {
			this.createdAt = createdAt;
		}

		public PaymentMode getPaymentMode() {
			return paymentMode;
		}

		public void setPaymentMode(PaymentMode paymentMode) {
			this.paymentMode = paymentMode;
		}

		public PaymentStatus getPaymentStatus() {
			return paymentStatus;
		}

		public void setPaymentStatus(PaymentStatus paymentStatus) {
			this.paymentStatus = paymentStatus;
		}

		public OrderStatus getStatus() {
			return status;
		}

		public void setStatus(OrderStatus status) {
			this.status = status;
		}

		public List<OrderItem> getItems() {
			return items;
		}

		public void setItems(List<OrderItem> items) {
			this.items = items;
		}
		
		

		public LocalDateTime getDeliveredAt() {
			return deliveredAt;
		}


		public void setDeliveredAt(LocalDateTime deliveredAt) {
			this.deliveredAt = deliveredAt;
		}

		 
	    public String getRazorpayOrderId() {
			return razorpayOrderId;
		}


		public void setRazorpayOrderId(String razorpayOrderId) {
			this.razorpayOrderId = razorpayOrderId;
		}


		public String getRazorpayPaymentId() {
			return razorpayPaymentId;
		}


		public void setRazorpayPaymentId(String razorpayPaymentId) {
			this.razorpayPaymentId = razorpayPaymentId;
		}


		public String getRazorpaySignature() {
			return razorpaySignature;
		}


		public void setRazorpaySignature(String razorpaySignature) {
			this.razorpaySignature = razorpaySignature;
		}
		


		public boolean isPaymentVerified() {
			return paymentVerified;
		}


		public void setPaymentVerified(boolean paymentVerified) {
			this.paymentVerified = paymentVerified;
		}


		@Override
		public String toString() {
		    return "Order [id=" + id +
		           ", totalAmount=" + totalAmount +
		           ", status=" + status +
		           ", paymentStatus=" + paymentStatus +
		           "]";
		}


		
		
	    
}
