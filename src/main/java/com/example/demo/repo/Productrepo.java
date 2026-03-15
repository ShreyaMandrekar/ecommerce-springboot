package com.example.demo.repo;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Product;

@Repository
public interface Productrepo extends JpaRepository<Product, Integer>{

	Product getProductById(int id);

	Page<Product> findByActiveTrueAndCategoryActiveTrue(Pageable pageable);
	
	Page<Product> findByCategoryIdAndActiveTrueAndCategoryActiveTrue(int categoryId,Pageable pageable);

	Page<Product> findAll(Pageable pageable);
	
	  // All products search
	Page<Product> findByNameContainingIgnoreCase(String keyword,Pageable pageable);

    // Category + search
	Page<Product> findByCategoryIdAndNameContainingIgnoreCase(int categoryId, String keyword,Pageable pageable);

    // Category only
	Page<Product> findByCategoryId(int categoryId,Pageable pageable);
	
	Page<Product> findByActiveTrueAndCategoryActiveTrueAndNameContainingIgnoreCase(
	        String keyword,
	        Pageable pageable
	);
}
