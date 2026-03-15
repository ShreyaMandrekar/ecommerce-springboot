package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.entity.Address;
import com.example.demo.entity.User;

public interface Addressrepo extends JpaRepository<Address, Integer>{

	 List<Address> findByUser(User user);

	 Address findByIdAndUser(int id, User user);
}
