package com.onda.inventory.controller;

import com.onda.inventory.entity.Attachment;
import com.onda.inventory.security.CustomUserDetails;
import com.onda.inventory.service.FileUploadService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
@Slf4j
public class FileUploadController {

    private final FileUploadService fileUploadService;

    @PostMapping("/upload")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<?> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("entityType") String entityType,
            @RequestParam("entityId") Long entityId,
            Authentication authentication) {
        
        try {
            // Get the user ID from the authenticated user
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Long uploadedByUserId = userDetails.getId();
            Attachment attachment = fileUploadService.uploadFile(file, entityType, entityId, uploadedByUserId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File uploaded successfully");
            response.put("attachment", attachment);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("File upload failed", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<byte[]> downloadFile(@PathVariable Long id) {
        try {
            Optional<Attachment> attachment = fileUploadService.getAttachment(id);
            if (attachment.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            
            byte[] fileContent = fileUploadService.downloadFile(id);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType(attachment.get().getContentType()));
            headers.setContentDispositionFormData("attachment", attachment.get().getFileName());
            headers.setContentLength(fileContent.length);
            
            return new ResponseEntity<>(fileContent, headers, HttpStatus.OK);
        } catch (Exception e) {
            log.error("File download failed", e);
            return ResponseEntity.internalServerError().build();
        }
    }

    @GetMapping("/entity/{entityType}/{entityId}")
    @PreAuthorize("hasRole('USER') or hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<Attachment>> getAttachmentsByEntity(
            @PathVariable String entityType,
            @PathVariable Long entityId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Attachment> attachments = fileUploadService.getAttachmentsByEntity(entityType, entityId, pageable);
            return ResponseEntity.ok(attachments);
        } catch (Exception e) {
            log.error("Failed to get attachments", e);
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<Attachment>> getAllAttachments(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Attachment> attachments = fileUploadService.getAllAttachments(pageable);
        return ResponseEntity.ok(attachments);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<?> deleteAttachment(@PathVariable Long id) {
        try {
            fileUploadService.deleteAttachment(id);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "File deleted successfully");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            log.error("File deletion failed", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    @GetMapping("/info/{id}")
    @PreAuthorize("hasRole('USER') or hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Attachment> getAttachmentInfo(@PathVariable Long id) {
        Optional<Attachment> attachment = fileUploadService.getAttachment(id);
        return attachment.map(ResponseEntity::ok)
                        .orElse(ResponseEntity.notFound().build());
    }
}
