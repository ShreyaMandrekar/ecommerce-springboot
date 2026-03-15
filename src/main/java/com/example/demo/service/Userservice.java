package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.exception.BusinessException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repo.Userrepo;



@Service
public class Userservice {

	@Autowired
	private Userrepo userrepo;
	
	@Autowired
	private BCryptPasswordEncoder bCryptPasswordEncoder;
	 
	public void register(User user)
	{
		if (user.getUsername() == null || user.getUsername().trim().isEmpty())
	        throw new BusinessException("Username is required");

	    if (user.getPassword() == null || user.getPassword().length() < 6)
	        throw new BusinessException("Password must be at least 6 characters");

	    if (userrepo.findByUsername(user.getUsername()) != null)
	        throw new BusinessException("Username already exists");

	    if (user.getEmail() == null || !user.getEmail().contains("@"))
	        throw new BusinessException("Invalid email address");
	    
        user.setRole("ROLE_USER");
        user.setStatus("ACTIVE");
		user.setPassword(bCryptPasswordEncoder.encode(user.getPassword()));
		userrepo.save(user);
	}
	
	public User getUserByUsername(String username) {
		User user = userrepo.findByUsername(username);

	    if (user == null)
	        throw new ResourceNotFoundException("User not found");

	    return user;
	}

	public void toggleUserStatus(int id) {
		User user = userrepo.findById(id)
		        .orElseThrow(() ->
		            new ResourceNotFoundException("User not found with id: " + id));

	    user.setStatus(user.getStatus().equals("ACTIVE") ? "BLOCKED" : "ACTIVE");
	    userrepo.save(user);
	}

	public void save(User user) {
	    userrepo.save(user);
	}

}
