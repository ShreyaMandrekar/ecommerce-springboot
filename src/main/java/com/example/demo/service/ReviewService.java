package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Product;
import com.example.demo.entity.Review;
import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Orderrepo;
import com.example.demo.repo.Productrepo;
import com.example.demo.repo.Reviewrepo;
import com.example.demo.repo.Userrepo;

@Service
public class ReviewService {
	 @Autowired
	    private Reviewrepo reviewrepo;

	    @Autowired
	    private Productrepo productrepo;

	    @Autowired
	    private Userrepo userrepo;

	    @Autowired
	    private Orderrepo orderrepo;
	    
	    
	    public void addReview(int productId, String username, int rating, String comment) {

	        User user = userrepo.findByUsername(username);
	        if (user == null)
	            throw new ResourceNotFoundException("User not found");

	        Product product = productrepo.findById(productId)
	                .orElseThrow(() ->
	                    new ResourceNotFoundException("Product not found with id: " + productId));


	        if (rating < 1 || rating > 5)
	            throw new BusinessException("Rating must be between 1 and 5");

	        if (comment != null && comment.length() > 1000)
	            throw new BusinessException("Comment is too long");

	        boolean hasPurchased =
	                orderrepo.hasUserPurchasedProduct(user.getId(), productId);

	        if (!hasPurchased)
	            throw new BusinessException("You can review only purchased products");

	        boolean alreadyReviewed =
	                reviewrepo.existsByProductIdAndUserId(productId, user.getId());

	        if (alreadyReviewed)
	            throw new BusinessException("You already reviewed this product");

	        Review review = new Review();
	        review.setProduct(product);
	        review.setUser(user);
	        review.setRating(rating);
	        review.setComment(comment);

	        reviewrepo.save(review);
	    }


	    public List<Review> getProductReviews(int productId) {
	        return reviewrepo.findByProductIdOrderByCreatedAtDesc(productId);
	    }
	}
