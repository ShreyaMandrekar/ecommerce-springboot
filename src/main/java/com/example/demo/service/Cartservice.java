package com.example.demo.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.CartItemrepo;
import com.example.demo.repo.Cartrepo;
import com.example.demo.repo.Productrepo;
import com.example.demo.repo.Userrepo;

@Service
public class Cartservice {
	 @Autowired
	    private Cartrepo cartrepo;

	    @Autowired
	    private CartItemrepo cartItemrepo;

	    @Autowired
	    private Userrepo userrepo;

	    @Autowired
	    private Productrepo productrepo;

	    
	    public Cart getOrCreateCart(User user) {
	        Cart cart = cartrepo.findByUser(user);

	        if (cart == null) {
	            cart = new Cart();
	            cart.setUser(user);
	            cart = cartrepo.save(cart);
	        }
	        return cart;
	    }


	    public void addToCart(int productId, String username) {

	        User user = userrepo.findByUsername(username);
	        Product product = productrepo.getProductById(productId);

	        if (product == null || !product.isActive()) {
	            throw new ResourceNotFoundException("Inactive or invalid product");
	        }

	        Cart cart = getOrCreateCart(user);

	        CartItem item = cartItemrepo.findByCartAndProduct(cart, product);

	        if (item != null) {

	            if (item.getQuantity() + 1 > product.getStock()) {
	                throw new BusinessException("Out of stock");
	            }

	            item.setQuantity(item.getQuantity() + 1);

	        } else {

	            if (product.getStock() < 1) {
	                throw new BusinessException("Out of stock");
	            }

	            item = new CartItem(cart, product, 1);
	        }

	        cartItemrepo.save(item);

	    }


	    public List<CartItem> getUserCartItems(String username) {

	        User user = userrepo.findByUsername(username);
	        Cart cart = cartrepo.findByUser(user);

	        if (cart == null) return List.of();

	        List<CartItem> items = cartItemrepo.findByCart(cart);

	        items.removeIf(i -> !i.getProduct().isActive());

	        return items;
	    }


	    public int getCartCount(String username) {

	        User user = userrepo.findByUsername(username);
	        Cart cart = cartrepo.findByUser(user);

	        if (cart == null) return 0;

	        return (int) cartItemrepo.findByCart(cart)
	                .stream()
	                .filter(i -> i.getProduct().isActive())
	                .count();
	    }


	    public BigDecimal getTotalAmount(String username) {

	        User user = userrepo.findByUsername(username);
	        Cart cart = cartrepo.findByUser(user);

	        if (cart == null) return BigDecimal.ZERO;

	        BigDecimal total = BigDecimal.ZERO;

	        for (CartItem item : cartItemrepo.findByCart(cart)) {

	            if (!item.getProduct().isActive()) continue;

	            Product product = item.getProduct();

	            BigDecimal price = product.getPrice(); // BigDecimal
	            BigDecimal discountPercent = BigDecimal.valueOf(product.getDiscount());

	            BigDecimal discountAmount = price
	                    .multiply(discountPercent)
	                    .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

	            BigDecimal effectivePrice = price.subtract(discountAmount);

	            BigDecimal itemTotal = effectivePrice
	                    .multiply(BigDecimal.valueOf(item.getQuantity()));

	            total = total.add(itemTotal);
	        }

	        return total;
	    }

	    
	    public BigDecimal getTotalSavings(String username) {

	        List<CartItem> cartItems = getUserCartItems(username);

	        BigDecimal totalSavings = BigDecimal.ZERO;

	        for (CartItem item : cartItems) {

	            if (!item.getProduct().isActive()) continue;

	            BigDecimal price = item.getProduct().getPrice();
	            BigDecimal discountPercent = BigDecimal.valueOf(item.getProduct().getDiscount());

	            BigDecimal discountAmount =
	                    price.multiply(discountPercent)
	                         .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

	            BigDecimal savingsPerItem =
	                    discountAmount.multiply(BigDecimal.valueOf(item.getQuantity()));

	            totalSavings = totalSavings.add(savingsPerItem);
	        }

	        return totalSavings;
	    }


	    public void updateQuantity(int cartItemId, int quantity) {

	    	CartItem item = cartItemrepo.findById(cartItemId).orElse(null);

	    	if (item == null) return;

	    	if (!item.getProduct().isActive()) {
	    	    cartItemrepo.delete(item);
	    	    return;
	    	}

	    	if (quantity <= 0) {
	    	    cartItemrepo.delete(item);
	    	    return;
	    	}

	    	if (quantity > item.getProduct().getStock()) {
	    	    throw new BusinessException("Exceeds stock");
	    	}

	    	item.setQuantity(quantity);
	    	cartItemrepo.save(item);

	    }


	    public void removeItem(int cartItemId) {
	        cartItemrepo.deleteById(cartItemId);
	    }
	}
