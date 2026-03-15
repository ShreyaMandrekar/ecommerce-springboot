package com.example.demo.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.User;
import java.util.List;

@Repository
public interface Userrepo extends JpaRepository<User, Integer>{

        User  findByUsername(String username);
        
        User findByEmail(String email);
        
        List<User> findByStatusNot(String status);

        User findByResetToken(String token);

        
}
