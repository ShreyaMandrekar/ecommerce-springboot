package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Cart;
import com.example.demo.entity.CartItem;
import com.example.demo.entity.Product;

public interface CartItemrepo extends JpaRepository<CartItem, Integer>{

	  CartItem findByCartAndProduct(Cart cart, Product product);

	    List<CartItem> findByCart(Cart cart);

	    void deleteByCart(Cart cart);
}
