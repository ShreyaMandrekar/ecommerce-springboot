package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Review;

public interface Reviewrepo extends JpaRepository<Review, Integer>{

	 List<Review> findByProductIdOrderByCreatedAtDesc(int productId);

     boolean existsByProductIdAndUserId(int productId, int userId);
}
