package com.example.demo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.context.Context;

import com.example.demo.entity.ContactMessage;
import com.example.demo.repo.ContactMessageRepo;

@Service
public class ContactMessageService {

    @Autowired
    private ContactMessageRepo contactrepo;

    @Autowired
    private EmailService emailService;

    public void save(ContactMessage message) {

    	contactrepo.save(message);

        Context context = new Context();
        context.setVariable("name", message.getName());
        context.setVariable("email", message.getEmail());
        context.setVariable("subject", message.getSubject());
        context.setVariable("message", message.getMessage());

        emailService.sendTemplateEmail(
                "shreyamandrekar353@gmail.com",  
                "New Contact Message Received",
                "email/contact-notification",
                context
        );
    }

    public List<ContactMessage> getAll() {
        return contactrepo.findAll();
    }

    public void markResolved(int id) {
        ContactMessage message = contactrepo.findById(id).orElseThrow();
        message.setStatus("RESOLVED");
        contactrepo.save(message);
    }
}