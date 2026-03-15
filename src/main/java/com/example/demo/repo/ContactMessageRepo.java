package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.ContactMessage;

public interface ContactMessageRepo extends JpaRepository<ContactMessage, Integer>{

	 List<ContactMessage> findByStatus(String status);
}
