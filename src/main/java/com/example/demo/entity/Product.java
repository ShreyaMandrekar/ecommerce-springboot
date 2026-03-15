package com.example.demo.entity;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
private int id;
@NotNull(message = "Name is required")
private String name;
@NotNull
@Column(nullable = false, precision = 10, scale = 2)
private BigDecimal price;
@NotNull
@Min(0)
@Max(100)
@Column(nullable = false)
private int discount;
@NotNull
@Min(value = 0, message = "Stock cannot be negative")
private int	stock;
@NotBlank(message = "Description is required")
private String description;
@NotBlank(message = "Brand name is required")
private String brandname;
private String image;

@Column(nullable = false)
private boolean active = true;

@ManyToOne
@JoinColumn(name = "category_id")
private Category category;

@OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
private List<Review> reviews = new ArrayList<>();


@AssertTrue(message = "Discount must be between 0 and 100")
public boolean isDiscountValid() {
    return discount >= 0 && discount <= 100;
}


public Product() {
	super();
	// TODO Auto-generated constructor stub
}

public Product(@NotNull(message = "Name is required") String name,
		@NotNull @Min(value = 1, message = "Price must be greater than 0") BigDecimal price,
		@NotNull @Min(value = 0, message = "Discount cannot be negative") int discount,
		@NotNull @Min(value = 0, message = "Stock cannot be negative") int stock,
		@NotBlank(message = "Description is required") String description,
		@NotBlank(message = "Brand name is required") String brandname, String image, boolean active, Category category
		) {
	super();
	this.name = name;
	this.price = price;
	this.discount = discount;
	this.stock = stock;
	this.description = description;
	this.brandname = brandname;
	this.image = image;
	this.active = active;
	this.category = category;
	
}

public Product(int id, @NotNull(message = "Name is required") String name,
		@NotNull @Min(value = 1, message = "Price must be greater than 0") BigDecimal price,
		@NotNull @Min(value = 0, message = "Discount cannot be negative") int discount,
		@NotNull @Min(value = 0, message = "Stock cannot be negative") int stock,
		@NotBlank(message = "Description is required") String description,
		@NotBlank(message = "Brand name is required") String brandname, String image, boolean active, Category category
		) {
	super();
	this.id = id;
	this.name = name;
	this.price = price;
	this.discount = discount;
	this.stock = stock;
	this.description = description;
	this.brandname = brandname;
	this.image = image;
	this.active = active;
	this.category = category;
	
}

public int getId() {
	return id;
}

public void setId(int id) {
	this.id = id;
}

public String getName() {
	return name;
}

public void setName(String name) {
	this.name = name;
}

public BigDecimal getPrice() {
	return price;
}

public void setPrice(BigDecimal price) {
	this.price = price;
}

public int getDiscount() {
	return discount;
}

public void setDiscount(int discount) {
	this.discount = discount;
}

public int getStock() {
	return stock;
}

public void setStock(int stock) {
	this.stock = stock;
}

public String getDescription() {
	return description;
}

public void setDescription(String description) {
	this.description = description;
}

public String getBrandname() {
	return brandname;
}

public void setBrandname(String brandname) {
	this.brandname = brandname;
}

public String getImage() {
	return image;
}

public void setImage(String image) {
	this.image = image;
}

public boolean isActive() {
	return active;
}

public void setActive(boolean active) {
	this.active = active;
}

public Category getCategory() {
	return category;
}

public void setCategory(Category category) {
	this.category = category;
}


@Override
public String toString() {
	return "Product [id=" + id + ", name=" + name + ", price=" + price + ", discount=" + discount + ", stock=" + stock
			+ ", description=" + description + ", brandname=" + brandname + ", image=" + image + ", active=" + active
			+ ", category=" + category + "]";
}
		

}