package com.example.demo.entity;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.Min;

@Entity
public class OrderItem {
	   @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private int id;

	   @ManyToOne(fetch = FetchType.EAGER)
	    @JoinColumn(name = "order_id", nullable = false)
	   private Order order;

	   @ManyToOne(fetch = FetchType.EAGER)
	   @JoinColumn(name = "product_id", nullable = false)
	   private Product product;

	   @Column(nullable = false)
	   private String productName;
	   
	   @Min(1)
	   @Column(nullable = false)
	   private int quantity;
	    
	   @Column(nullable = false)
	   private BigDecimal unitPrice;

		public OrderItem() {
			super();
			// TODO Auto-generated constructor stub
		}
		public OrderItem(int id, Order order, Product product, String productName, int quantity, BigDecimal unitPrice) {
			super();
			this.id = id;
			this.order = order;
			this.product = product;
			this.productName = productName;
			this.quantity = quantity;
			this.unitPrice = unitPrice;
		}
		public OrderItem(Order order, Product product, String productName, int quantity, BigDecimal unitPrice) {
			super();
			this.order = order;
			this.product = product;
			this.productName = productName;
			this.quantity = quantity;
			this.unitPrice = unitPrice;
		}
		public int getId() {
			return id;
		}
		public void setId(int id) {
			this.id = id;
		}
		public Order getOrder() {
			return order;
		}
		public void setOrder(Order order) {
			this.order = order;
		}
		public Product getProduct() {
			return product;
		}
		public void setProduct(Product product) {
			this.product = product;
		}
		public String getProductName() {
			return productName;
		}
		public void setProductName(String productName) {
			this.productName = productName;
		}
		public int getQuantity() {
			return quantity;
		}
		public void setQuantity(int quantity) {
			this.quantity = quantity;
		}
		public BigDecimal getUnitPrice() {
			return unitPrice;
		}
		public void setUnitPrice(BigDecimal unitPrice) {
			this.unitPrice = unitPrice;
		}
		@Override
		public String toString() {
			return "OrderItem [id=" + id + ", order=" + order + ", product=" + product + ", productName=" + productName
					+ ", quantity=" + quantity + ", price=" + unitPrice + "]";
		}
		
	    
	    
	    
}
