package com.onda.inventory.service;

import com.onda.inventory.model.Forum;
import com.onda.inventory.model.ForumMessage;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.ForumMessageRepository;
import com.onda.inventory.repository.ForumRepository;
import com.onda.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ForumService {

    private final ForumRepository forumRepository;
    private final ForumMessageRepository forumMessageRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Transactional(readOnly = true)
    public List<Forum> getAllForums() {
        return forumRepository.findAll();
    }
    
    @Transactional(readOnly = true)
    public List<Forum> getForumsForUser(Long userId, String userRole) {
        if ("TECHNICIAN".equals(userRole)) {
            // Technicians only see forums they created or participated in
            return forumRepository.findForumsForTechnician(userId);
        } else {
            // Admins see all forums
            return forumRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Forum getForumById(Long id) {
        return forumRepository.findById(id).orElseThrow(() -> new RuntimeException("Forum not found"));
    }

    @Transactional
    public Forum createForum(String title, String initialMessage, Long userId) {
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        Forum forum = new Forum();
        forum.setTitle(title);
        forum.setCreatedByTechnicien(user);

        Forum savedForum = forumRepository.save(forum);

        ForumMessage forumMessage = new ForumMessage();
        forumMessage.setForum(savedForum);
        forumMessage.setTechnicien(user);
        forumMessage.setMessage(initialMessage);
        ForumMessage savedMessage = forumMessageRepository.save(forumMessage);

        // Send email notification to admin
        emailService.sendNewForumNotificationToAdmin(savedForum, user);

        return savedForum;
    }

    @Transactional
    public ForumMessage postReply(Long forumId, String message, Long userId) {
        Forum forum = getForumById(forumId);
        User user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

        if (forum.getStatus() == Forum.ForumStatus.CLOSED) {
            throw new RuntimeException("Cannot post reply to a closed forum");
        }

        ForumMessage reply = new ForumMessage();
        reply.setForum(forum);
        reply.setTechnicien(user);
        reply.setMessage(message);

        ForumMessage savedReply = forumMessageRepository.save(reply);

        // Send email notification to admin
        emailService.sendNewMessageNotificationToAdmin(forum, savedReply, user);

        return savedReply;
    }
}
