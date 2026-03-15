package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Category;

public interface Categoryrepo extends JpaRepository<Category, Integer>{


	Category getCategoryById(int id);

    List<Category> findByActiveTrue();
    
    Category findByName(String name);

    boolean existsByName(String name);

}
