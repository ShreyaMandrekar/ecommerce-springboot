package com.example.demo.controller;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.User;
import com.example.demo.repo.Userrepo;

@Controller
public class AuthController {

	   @Autowired
	    private Userrepo userrepo;

	    @Autowired
	    private JavaMailSender mailSender;

	    @Autowired
	    private BCryptPasswordEncoder passwordEncoder;
	    
	    @GetMapping("/forgot-password")
	    public String forgotPasswordPage() {
	        return "forgot-password";
	    }

	    @PostMapping("/forgot-password")
	    public String processForgotPassword(@RequestParam String email) {

	        User user = userrepo.findByEmail(email);

	        if (user != null) {

	            String token = UUID.randomUUID().toString();

	            user.setResetToken(token);
	            user.setTokenExpiry(LocalDateTime.now().plusMinutes(30));

	            userrepo.save(user);

	            String resetLink = "http://localhost:8080/reset-password?token=" + token;

	            sendResetEmail(user.getEmail(), resetLink);
	        }

	        return "redirect:/login?resetSent";
	    }

		
		
		private void sendResetEmail(String to, String link) {

		    SimpleMailMessage message = new SimpleMailMessage();
		    message.setTo(to);
		    message.setSubject("Password Reset Request");
		    message.setText("Click the link to reset your password:\n" + link);

		    mailSender.send(message);
		}

		
		@GetMapping("/reset-password")
		public String resetPasswordPage(@RequestParam String token, Model model) {
		    model.addAttribute("token", token);
		    return "reset-password";
		}

		@PostMapping("/reset-password")
		public String processResetPassword(@RequestParam String token,
		                                   @RequestParam String password) {

		    User user = userrepo.findByResetToken(token);

		    if (user == null || user.getTokenExpiry().isBefore(LocalDateTime.now())) {
		        return "redirect:/login?invalidToken";
		    }

		    user.setPassword(passwordEncoder.encode(password));
		    user.setResetToken(null);
		    user.setTokenExpiry(null);

		    userrepo.save(user);

		    return "redirect:/login?resetSuccess";
		}


}
