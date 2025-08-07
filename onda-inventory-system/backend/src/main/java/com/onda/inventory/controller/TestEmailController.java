package com.onda.inventory.controller;

import com.onda.inventory.service.EmailService;
import com.onda.inventory.entity.User;
import com.onda.inventory.model.Forum;
import com.onda.inventory.model.ForumMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/test")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class TestEmailController {

    private final EmailService emailService;

    @PostMapping("/email")
    public ResponseEntity<String> testEmail() {
        try {
            // Create test objects
            User testUser = new User();
            testUser.setFirstName("Test");
            testUser.setLastName("Technician");
            testUser.setRole(User.Role.TECHNICIAN);
            
            Forum testForum = new Forum();
            testForum.setTitle("Test Forum - Email Notification");
            
            ForumMessage testMessage = new ForumMessage();
            testMessage.setMessage("This is a test message to verify Gmail notifications are working.");
            
            // Send test email
            emailService.sendNewMessageNotificationToAdmin(testForum, testMessage, testUser);
            
            return ResponseEntity.ok("Test email sent successfully! Check your Gmail inbox.");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Email sending failed: " + e.getMessage());
        }
    }
}
