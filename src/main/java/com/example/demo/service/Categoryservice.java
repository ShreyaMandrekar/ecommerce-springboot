package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Category;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Categoryrepo;

@Service
public class Categoryservice {
	 @Autowired
	    private Categoryrepo categoryrepo;

	 public List<Category> getAllCategories() {
		    return categoryrepo.findAll();
		}

	 
	    public List<Category> getActiveCategories() {
	        return categoryrepo.findByActiveTrue();
	    }

	    public Category getCategoryById(int id) {

	        Category category = categoryrepo.getCategoryById(id);

	        if (category == null) {
	            throw new ResourceNotFoundException("Category not found with id: " + id);
	        }

	        return category;
	    }


	    public void save(Category category) {

	        Category existing = categoryrepo.findByName(category.getName());

	        if (existing != null && existing.getId() != category.getId()) {

	            throw new BusinessException("Category already exists");
	        }

	        categoryrepo.save(category);
	    }


}
