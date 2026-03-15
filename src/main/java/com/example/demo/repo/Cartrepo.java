package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Cart;
import com.example.demo.entity.User;


public interface Cartrepo extends JpaRepository<Cart, Integer>{
	
	 Cart findByUser(User user);

}
