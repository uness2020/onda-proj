package com.onda.inventory.controller;

import com.onda.inventory.model.Forum;
import com.onda.inventory.model.ForumMessage;
import com.onda.inventory.service.ForumService;
import com.onda.inventory.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/api/forums")
@RequiredArgsConstructor
@CrossOrigin(origins = "*", maxAge = 3600)
public class ForumController {

    private final ForumService forumService;
    private final JwtUtil jwtUtil;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<List<Forum>> getAllForums(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            Long userId = jwtUtil.extractUserId(token);
            String userRole = jwtUtil.extractRole(token);
            return ResponseEntity.ok(forumService.getForumsForUser(userId, userRole));
        }
        // Fallback to all forums if token extraction fails
        return ResponseEntity.ok(forumService.getAllForums());
    }
    
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Forum> getForumById(@PathVariable Long id) {
        return ResponseEntity.ok(forumService.getForumById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Forum> createForum(@RequestBody CreateForumRequest request) {
        // Note: In a real app, you'd get the user ID from the security context.
        // For now, we'll pass it in the request for simplicity.
        return ResponseEntity.ok(forumService.createForum(request.getTitle(), request.getMessage(), request.getUserId()));
    }

    @PostMapping("/{id}/messages")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<ForumMessage> postReply(@PathVariable Long id, @RequestBody PostReplyRequest request) {
        return ResponseEntity.ok(forumService.postReply(id, request.getMessage(), request.getUserId()));
    }

    // DTOs for requests
    @lombok.Data
    static class CreateForumRequest {
        private String title;
        private String message;
        private Long userId;
    }

    @lombok.Data
    static class PostReplyRequest {
        private String message;
        private Long userId;
    }
}
