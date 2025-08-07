package com.onda.inventory.service;

import com.onda.inventory.entity.Attachment;
import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.Ticket;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.AttachmentRepository;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.TicketRepository;
import com.onda.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FileUploadService {

    private final AttachmentRepository attachmentRepository;
    private final EquipmentRepository equipmentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    @Value("${app.upload.max-file-size:10485760}") // 10MB
    private long maxFileSize;

    private final List<String> allowedExtensions = List.of(
        "jpg", "jpeg", "png", "gif", "pdf", "doc", "docx", "xls", "xlsx", "txt"
    );

    public Attachment uploadFile(MultipartFile file, String entityType, Long entityId, Long uploadedByUserId) {
        validateFile(file);
        
        String fileName = generateUniqueFileName(file.getOriginalFilename());
        Path uploadPath = createUploadDirectory();
        Path filePath = uploadPath.resolve(fileName);
        
        try {
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            log.info("File uploaded successfully: {}", fileName);
        } catch (IOException e) {
            log.error("Failed to upload file: {}", fileName, e);
            throw new RuntimeException("Failed to upload file: " + e.getMessage());
        }
        
        Attachment attachment = new Attachment();
        attachment.setFileName(file.getOriginalFilename());
        attachment.setStoredFileName(fileName);
        attachment.setFilePath(filePath.toString());
        attachment.setFileSize(file.getSize());
        attachment.setContentType(file.getContentType());
        // Get the user entity
        User uploadedByUser = userRepository.findById(uploadedByUserId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + uploadedByUserId));
        attachment.setUploadedBy(uploadedByUser);
        attachment.setUploadedAt(LocalDateTime.now());
        
        // Set entity relationships
        setEntityRelationship(attachment, entityType, entityId);
        
        return attachmentRepository.save(attachment);
    }

    public Optional<Attachment> getAttachment(Long id) {
        return attachmentRepository.findById(id);
    }

    public Page<Attachment> getAttachmentsByEntity(String entityType, Long entityId, Pageable pageable) {
        return switch (entityType.toLowerCase()) {
            case "equipment" -> attachmentRepository.findByEquipmentIdOrderByUploadedAtDesc(entityId, pageable);
            case "ticket" -> attachmentRepository.findByTicketIdOrderByUploadedAtDesc(entityId, pageable);
            case "user" -> attachmentRepository.findByUserIdOrderByUploadedAtDesc(entityId, pageable);
            default -> throw new IllegalArgumentException("Invalid entity type: " + entityType);
        };
    }

    public Page<Attachment> getAllAttachments(Pageable pageable) {
        return attachmentRepository.findAllByOrderByUploadedAtDesc(pageable);
    }

    public void deleteAttachment(Long id) {
        Optional<Attachment> attachment = attachmentRepository.findById(id);
        if (attachment.isPresent()) {
            try {
                Files.deleteIfExists(Paths.get(attachment.get().getFilePath()));
                attachmentRepository.deleteById(id);
                log.info("Attachment deleted successfully: {}", attachment.get().getFileName());
            } catch (IOException e) {
                log.error("Failed to delete file: {}", attachment.get().getFileName(), e);
                throw new RuntimeException("Failed to delete file: " + e.getMessage());
            }
        }
    }

    public byte[] downloadFile(Long id) {
        Optional<Attachment> attachment = attachmentRepository.findById(id);
        if (attachment.isPresent()) {
            try {
                Path filePath = Paths.get(attachment.get().getFilePath());
                return Files.readAllBytes(filePath);
            } catch (IOException e) {
                log.error("Failed to read file: {}", attachment.get().getFileName(), e);
                throw new RuntimeException("Failed to read file: " + e.getMessage());
            }
        }
        throw new RuntimeException("Attachment not found");
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        if (file.getSize() > maxFileSize) {
            throw new IllegalArgumentException("File size exceeds maximum allowed size");
        }
        
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.trim().isEmpty()) {
            throw new IllegalArgumentException("File name is invalid");
        }
        
        String extension = getFileExtension(fileName);
        if (!allowedExtensions.contains(extension.toLowerCase())) {
            throw new IllegalArgumentException("File type not allowed: " + extension);
        }
    }

    private String generateUniqueFileName(String originalFileName) {
        String extension = getFileExtension(originalFileName);
        String baseName = originalFileName.substring(0, originalFileName.lastIndexOf('.'));
        return baseName + "_" + UUID.randomUUID().toString() + "." + extension;
    }

    private String getFileExtension(String fileName) {
        return StringUtils.getFilenameExtension(fileName);
    }

    private Path createUploadDirectory() {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            return uploadPath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to create upload directory: " + e.getMessage());
        }
    }

    private void setEntityRelationship(Attachment attachment, String entityType, Long entityId) {
        switch (entityType.toLowerCase()) {
            case "equipment" -> {
                Equipment equipment = equipmentRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Equipment not found"));
                attachment.setEquipment(equipment);
            }
            case "ticket" -> {
                Ticket ticket = ticketRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("Ticket not found"));
                attachment.setTicket(ticket);
            }
            case "user" -> {
                User user = userRepository.findById(entityId)
                    .orElseThrow(() -> new RuntimeException("User not found"));
                attachment.setUser(user);
            }
            default -> throw new IllegalArgumentException("Invalid entity type: " + entityType);
        }
    }
}
