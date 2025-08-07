package com.onda.inventory.repository;

import com.onda.inventory.entity.Attachment;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AttachmentRepository extends JpaRepository<Attachment, Long> {

    Page<Attachment> findByEquipmentIdOrderByUploadedAtDesc(Long equipmentId, Pageable pageable);
    
    Page<Attachment> findByTicketIdOrderByUploadedAtDesc(Long ticketId, Pageable pageable);
    
    Page<Attachment> findByUserIdOrderByUploadedAtDesc(Long userId, Pageable pageable);
    
    Page<Attachment> findAllByOrderByUploadedAtDesc(Pageable pageable);
    
    List<Attachment> findByEquipmentId(Long equipmentId);
    
    List<Attachment> findByTicketId(Long ticketId);
    
    List<Attachment> findByUserId(Long userId);
    
    @Query("SELECT a FROM Attachment a WHERE a.uploadedBy = :uploadedBy ORDER BY a.uploadedAt DESC")
    Page<Attachment> findByUploadedByOrderByUploadedAtDesc(@Param("uploadedBy") String uploadedBy, Pageable pageable);
    
    @Query("SELECT a FROM Attachment a WHERE a.contentType LIKE %:contentType% ORDER BY a.uploadedAt DESC")
    Page<Attachment> findByContentTypeContainingOrderByUploadedAtDesc(@Param("contentType") String contentType, Pageable pageable);
    
    @Query("SELECT a FROM Attachment a WHERE a.fileName LIKE %:fileName% ORDER BY a.uploadedAt DESC")
    Page<Attachment> findByFileNameContainingIgnoreCaseOrderByUploadedAtDesc(@Param("fileName") String fileName, Pageable pageable);
    
    @Query("SELECT a FROM Attachment a WHERE a.uploadedAt BETWEEN :startDate AND :endDate ORDER BY a.uploadedAt DESC")
    Page<Attachment> findByUploadedAtBetweenOrderByUploadedAtDesc(
        @Param("startDate") LocalDateTime startDate, 
        @Param("endDate") LocalDateTime endDate, 
        Pageable pageable
    );
    
    @Query("SELECT COUNT(a) FROM Attachment a WHERE a.equipment.id = :equipmentId")
    long countByEquipmentId(@Param("equipmentId") Long equipmentId);
    
    @Query("SELECT COUNT(a) FROM Attachment a WHERE a.ticket.id = :ticketId")
    long countByTicketId(@Param("ticketId") Long ticketId);
    
    @Query("SELECT COUNT(a) FROM Attachment a WHERE a.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    @Query("SELECT SUM(a.fileSize) FROM Attachment a")
    Long getTotalFileSize();
    
    @Query("SELECT SUM(a.fileSize) FROM Attachment a WHERE a.uploadedBy = :uploadedBy")
    Long getTotalFileSizeByUser(@Param("uploadedBy") String uploadedBy);
}
