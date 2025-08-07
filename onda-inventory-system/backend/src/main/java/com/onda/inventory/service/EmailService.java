package com.onda.inventory.service;

import com.onda.inventory.entity.User;
import com.onda.inventory.model.Forum;
import com.onda.inventory.model.ForumMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from:noreply@onda.ma}")
    private String fromEmail;

    @Value("${app.mail.admin.email:admin@onda.ma}")
    private String adminEmail;

    @Value("${app.mail.enabled:false}")
    private boolean emailEnabled;

    public void sendNewMessageNotificationToAdmin(Forum forum, ForumMessage message, User sender) {
        if (!emailEnabled) {
            log.info("Email notifications are disabled. Skipping notification for forum: {}", forum.getTitle());
            return;
        }

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(adminEmail);
            mailMessage.setSubject("Nouveau message dans la messagerie - " + forum.getTitle());
            
            String emailBody = buildMessageNotificationBody(forum, message, sender);
            mailMessage.setText(emailBody);

            mailSender.send(mailMessage);
            log.info("Email notification sent to admin for forum: {} by user: {}", 
                    forum.getTitle(), sender.getFullName());
        } catch (Exception e) {
            log.error("Failed to send email notification for forum: {} - Error: {}", 
                    forum.getTitle(), e.getMessage());
        }
    }

    public void sendNewForumNotificationToAdmin(Forum forum, User creator) {
        if (!emailEnabled) {
            log.info("Email notifications are disabled. Skipping notification for new forum: {}", forum.getTitle());
            return;
        }

        try {
            SimpleMailMessage mailMessage = new SimpleMailMessage();
            mailMessage.setFrom(fromEmail);
            mailMessage.setTo(adminEmail);
            mailMessage.setSubject("Nouveau sujet créé dans la messagerie - " + forum.getTitle());
            
            String emailBody = buildForumNotificationBody(forum, creator);
            mailMessage.setText(emailBody);

            mailSender.send(mailMessage);
            log.info("Email notification sent to admin for new forum: {} by user: {}", 
                    forum.getTitle(), creator.getFullName());
        } catch (Exception e) {
            log.error("Failed to send email notification for new forum: {} - Error: {}", 
                    forum.getTitle(), e.getMessage());
        }
    }

    private String buildMessageNotificationBody(Forum forum, ForumMessage message, User sender) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
        
        return String.format(
            "Bonjour,\n\n" +
            "Un nouveau message a été posté dans la messagerie ONDA Inventory System.\n\n" +
            "DÉTAILS DU MESSAGE:\n" +
            "Sujet: %s\n" +
            "Auteur: %s (%s)\n" +
            "Date: %s\n\n" +
            "MESSAGE:\n" +
            "%s\n\n" +
            "Cordialement,\n" +
            "Système ONDA Inventory",
            forum.getTitle(),
            sender.getFullName(),
            sender.getRole(),
            message.getCreatedAt().format(formatter),
            message.getMessage()
        );
    }

    private String buildForumNotificationBody(Forum forum, User creator) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy à HH:mm");
        
        return String.format(
            "Bonjour,\n\n" +
            "Un nouveau sujet a été créé dans la messagerie ONDA Inventory System.\n\n" +
            "DÉTAILS DU SUJET:\n" +
            "Titre: %s\n" +
            "Créé par: %s (%s)\n" +
            "Date: %s\n\n" +
            "Cordialement,\n" +
            "Système ONDA Inventory",
            forum.getTitle(),
            creator.getFullName(),
            creator.getRole(),
            forum.getCreatedAt().format(formatter)
        );
    }
}
