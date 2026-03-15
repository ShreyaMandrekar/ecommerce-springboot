package com.example.demo.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;
import org.thymeleaf.spring6.SpringTemplateEngine;

import com.example.demo.exception.BusinessException;

import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
	
	@Autowired
    private JavaMailSender mailSender;

    @Autowired
    private SpringTemplateEngine templateEngine;

	public void sendTemplateEmail(String to, String subject, String templateName, Context context) {

		if (to == null || to.trim().isEmpty())
			throw new BusinessException("Recipient email is required");

		try {

			String htmlContent = templateEngine.process(templateName, context);

			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true);

			helper.setTo(to);
			helper.setSubject(subject);
			helper.setText(htmlContent, true);

			mailSender.send(message);

		} catch (Exception e) {

			System.err.println("Email sending failed: " + e.getMessage());

		}
	}

}