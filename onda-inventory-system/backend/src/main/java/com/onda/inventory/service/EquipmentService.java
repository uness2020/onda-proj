package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.EquipmentHistory;
import com.onda.inventory.entity.User;
import com.onda.inventory.entity.Attachment;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.EquipmentHistoryRepository;
import com.onda.inventory.repository.UserRepository;
import com.onda.inventory.repository.AttachmentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class EquipmentService {
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private EquipmentHistoryRepository equipmentHistoryRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private AttachmentRepository attachmentRepository;
    
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    public List<Equipment> getAllEquipment() {
        List<Equipment> equipment = equipmentRepository.findAll();
        populateImageUrls(equipment);
        return equipment;
    }
    
    public Page<Equipment> getAllEquipment(Pageable pageable) {
        return equipmentRepository.findAll(pageable);
    }
    
    public Optional<Equipment> getEquipmentById(Long id) {
        return equipmentRepository.findById(id);
    }
    
    public Optional<Equipment> getEquipmentByAssetTag(String assetTag) {
        return equipmentRepository.findByAssetTag(assetTag);
    }
    
    public List<Equipment> getEquipmentByStatus(Equipment.Status status) {
        return equipmentRepository.findByStatus(status);
    }
    
    public List<Equipment> getEquipmentByCategory(Long categoryId) {
        return equipmentRepository.findByCategoryId(categoryId);
    }
    
    public List<Equipment> getEquipmentByAssignedUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(equipmentRepository::findByAssignedTo).orElse(List.of());
    }
    
    public Page<Equipment> searchEquipment(String searchTerm, Pageable pageable) {
        return equipmentRepository.findBySearchTerm(searchTerm, pageable);
    }
    
    public Equipment createEquipment(Equipment equipment, Long createdBy) {
        // Validate unique constraints
        if (equipmentRepository.existsByAssetTag(equipment.getAssetTag())) {
            throw new RuntimeException("Asset tag already exists: " + equipment.getAssetTag());
        }
        
        // Handle empty serial number - convert to null for database
        if (equipment.getSerialNumber() != null && equipment.getSerialNumber().trim().isEmpty()) {
            equipment.setSerialNumber(null);
        }
        
        // Check for duplicate serial number only if not null/empty
        if (equipment.getSerialNumber() != null && 
            equipmentRepository.existsBySerialNumber(equipment.getSerialNumber())) {
            throw new RuntimeException("Serial number already exists: " + equipment.getSerialNumber());
        }
        
        Equipment savedEquipment = equipmentRepository.save(equipment);
        
        // Log creation in history
        logEquipmentHistory(savedEquipment, "CREATED", null, savedEquipment, createdBy);
        
        // Send notification for new equipment
        notificationService.createNotification(
            createdBy,
            "New Equipment Added",
            "Equipment " + equipment.getName() + " (" + equipment.getAssetTag() + ") has been added to inventory.",
            "SUCCESS",
            "EQUIPMENT",
            savedEquipment.getId()
        );
        
        return savedEquipment;
    }
    
    public Equipment updateEquipment(Long id, Equipment equipmentDetails, Long updatedBy) {
        Equipment equipment = equipmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + id));
        
        // Store old values for history
        Equipment oldEquipment = new Equipment();
        copyEquipmentProperties(equipment, oldEquipment);
        
        // Update fields
        equipment.setName(equipmentDetails.getName());
        equipment.setDescription(equipmentDetails.getDescription());
        equipment.setCategory(equipmentDetails.getCategory());
        equipment.setBrand(equipmentDetails.getBrand());
        equipment.setModel(equipmentDetails.getModel());
        equipment.setSerialNumber(equipmentDetails.getSerialNumber());
        equipment.setPurchaseDate(equipmentDetails.getPurchaseDate());
        equipment.setPurchasePrice(equipmentDetails.getPurchasePrice());
        equipment.setWarrantyExpiry(equipmentDetails.getWarrantyExpiry());
        equipment.setConditionStatus(equipmentDetails.getConditionStatus());
        equipment.setLocation(equipmentDetails.getLocation());
        equipment.setNotes(equipmentDetails.getNotes());
        
        // Handle assignment
        equipment.setAssignedTo(equipmentDetails.getAssignedTo());
        
        // Update status based on assignment
        if (equipmentDetails.getAssignedTo() != null) {
            equipment.setStatus(Equipment.Status.ASSIGNED);
        } else if (equipment.getStatus() == Equipment.Status.ASSIGNED) {
            equipment.setStatus(Equipment.Status.AVAILABLE);
        } else {
            equipment.setStatus(equipmentDetails.getStatus());
        }
        
        Equipment savedEquipment = equipmentRepository.save(equipment);
        
        // Log update in history
        logEquipmentHistory(savedEquipment, "UPDATED", oldEquipment, savedEquipment, updatedBy);
        
        return savedEquipment;
    }
    
    public Equipment updateEquipmentWithAssignment(Long id, Map<String, Object> equipmentData, Long updatedBy) {
        Equipment equipment = equipmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + id));
        
        // Store old values for history
        Equipment oldEquipment = new Equipment();
        copyEquipmentProperties(equipment, oldEquipment);
        
        // Update basic fields
        if (equipmentData.containsKey("name")) {
            equipment.setName((String) equipmentData.get("name"));
        }
        if (equipmentData.containsKey("description")) {
            equipment.setDescription((String) equipmentData.get("description"));
        }
        if (equipmentData.containsKey("brand")) {
            equipment.setBrand((String) equipmentData.get("brand"));
        }
        if (equipmentData.containsKey("model")) {
            equipment.setModel((String) equipmentData.get("model"));
        }
        if (equipmentData.containsKey("serialNumber")) {
            String serialNumber = (String) equipmentData.get("serialNumber");
            // Handle empty string as null to avoid unique constraint violation
            equipment.setSerialNumber(serialNumber != null && !serialNumber.trim().isEmpty() ? serialNumber.trim() : null);
        }
        if (equipmentData.containsKey("location")) {
            equipment.setLocation((String) equipmentData.get("location"));
        }
        if (equipmentData.containsKey("notes")) {
            equipment.setNotes((String) equipmentData.get("notes"));
        }
        if (equipmentData.containsKey("conditionStatus")) {
            equipment.setConditionStatus(Equipment.ConditionStatus.valueOf((String) equipmentData.get("conditionStatus")));
        }
        
        // Handle assignment
        if (equipmentData.containsKey("assignedToId")) {
            String assignedToIdStr = (String) equipmentData.get("assignedToId");
            if (assignedToIdStr != null && !assignedToIdStr.isEmpty()) {
                Long assignedToId = Long.valueOf(assignedToIdStr);
                User assignedUser = userRepository.findById(assignedToId)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + assignedToId));
                equipment.setAssignedTo(assignedUser);
                equipment.setStatus(Equipment.Status.ASSIGNED);
            } else {
                equipment.setAssignedTo(null);
                if (equipment.getStatus() == Equipment.Status.ASSIGNED) {
                    equipment.setStatus(Equipment.Status.AVAILABLE);
                }
            }
        }
        
        // Handle status if provided and not overridden by assignment logic
        if (equipmentData.containsKey("status") && equipment.getAssignedTo() == null) {
            equipment.setStatus(Equipment.Status.valueOf((String) equipmentData.get("status")));
        }
        
        Equipment savedEquipment = equipmentRepository.save(equipment);
        
        // Log update in history
        logEquipmentHistory(savedEquipment, "UPDATED", oldEquipment, savedEquipment, updatedBy);
        
        return savedEquipment;
    }
    
    public Equipment assignEquipment(Long equipmentId, Long userId, Long assignedBy) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        
        if (equipment.getStatus() != Equipment.Status.AVAILABLE) {
            throw new RuntimeException("Equipment is not available for assignment");
        }
        
        Equipment oldEquipment = new Equipment();
        copyEquipmentProperties(equipment, oldEquipment);
        
        equipment.setAssignedTo(user);
        equipment.setStatus(Equipment.Status.ASSIGNED);
        
        Equipment savedEquipment = equipmentRepository.save(equipment);
        
        // Log assignment in history
        logEquipmentHistory(savedEquipment, "ASSIGNED", oldEquipment, savedEquipment, assignedBy);
        
        // Send notification to assigned user
        notificationService.createNotification(
            userId,
            "Equipment Assigned",
            "Equipment " + equipment.getName() + " (" + equipment.getAssetTag() + ") has been assigned to you.",
            "INFO",
            "EQUIPMENT",
            savedEquipment.getId()
        );
        
        return savedEquipment;
    }
    
    public Equipment unassignEquipment(Long equipmentId, Long unassignedBy) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        if (equipment.getStatus() != Equipment.Status.ASSIGNED) {
            throw new RuntimeException("Equipment is not currently assigned");
        }
        
        Equipment oldEquipment = new Equipment();
        copyEquipmentProperties(equipment, oldEquipment);
        
        Long previousUserId = equipment.getAssignedTo().getId();
        equipment.setAssignedTo(null);
        equipment.setStatus(Equipment.Status.AVAILABLE);
        
        Equipment savedEquipment = equipmentRepository.save(equipment);
        
        // Log unassignment in history
        logEquipmentHistory(savedEquipment, "UNASSIGNED", oldEquipment, savedEquipment, unassignedBy);
        
        // Send notification to previously assigned user
        notificationService.createNotification(
            previousUserId,
            "Equipment Unassigned",
            "Equipment " + equipment.getName() + " (" + equipment.getAssetTag() + ") has been unassigned from you.",
            "INFO",
            "EQUIPMENT",
            savedEquipment.getId()
        );
        
        return savedEquipment;
    }
    
    public void deleteEquipment(Long id, Long deletedBy) {
        Equipment equipment = equipmentRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + id));
        
        // Log deletion in history before deleting
        logEquipmentHistory(equipment, "DELETED", equipment, null, deletedBy);
        
        equipmentRepository.delete(equipment);
    }
    
    public List<Equipment> getWarrantyExpiringEquipment(int days) {
        LocalDate endDate = LocalDate.now().plusDays(days);
        return equipmentRepository.findByWarrantyExpiryBetween(LocalDate.now(), endDate);
    }
    
    public List<Equipment> getExpiredWarrantyEquipment() {
        return equipmentRepository.findByWarrantyExpired(LocalDate.now());
    }
    
    public long getEquipmentCountByStatus(Equipment.Status status) {
        return equipmentRepository.countByStatus(status);
    }
    
    private void logEquipmentHistory(Equipment equipment, String action, 
                                   Equipment oldValues, Equipment newValues, Long changedBy) {
        try {
            EquipmentHistory history = new EquipmentHistory();
            history.setEquipment(equipment);
            history.setAction(action);
            
            if (oldValues != null) {
                history.setOldValue(objectMapper.writeValueAsString(oldValues));
            }
            
            if (newValues != null) {
                history.setNewValue(objectMapper.writeValueAsString(newValues));
            }
            
            User changedByUser = userRepository.findById(changedBy).orElse(null);
            history.setChangedBy(changedByUser);
            
            equipmentHistoryRepository.save(history);
        } catch (Exception e) {
            // Log error but don't fail the main operation
            System.err.println("Failed to log equipment history: " + e.getMessage());
        }
    }
    
    private void copyEquipmentProperties(Equipment source, Equipment target) {
        target.setId(source.getId());
        target.setAssetTag(source.getAssetTag());
        target.setName(source.getName());
        target.setDescription(source.getDescription());
        target.setCategory(source.getCategory());
        target.setBrand(source.getBrand());
        target.setModel(source.getModel());
        target.setSerialNumber(source.getSerialNumber());
        target.setPurchaseDate(source.getPurchaseDate());
        target.setPurchasePrice(source.getPurchasePrice());
        target.setWarrantyExpiry(source.getWarrantyExpiry());
        target.setStatus(source.getStatus());
        target.setConditionStatus(source.getConditionStatus());
        target.setLocation(source.getLocation());
        target.setAssignedTo(source.getAssignedTo());
        target.setNotes(source.getNotes());
    }
    
    private void populateImageUrls(List<Equipment> equipmentList) {
        for (Equipment equipment : equipmentList) {
            populateImageUrl(equipment);
        }
    }
    
    private void populateImageUrl(Equipment equipment) {
        try {
            System.out.println("DEBUG: Looking for attachments for equipment ID: " + equipment.getId());
            List<Attachment> attachments = attachmentRepository.findByEquipmentId(equipment.getId());
            System.out.println("DEBUG: Found " + attachments.size() + " attachments for equipment " + equipment.getId());
            
            if (!attachments.isEmpty()) {
                // Debug: print all attachments
                for (Attachment att : attachments) {
                    System.out.println("DEBUG: Attachment ID: " + att.getId() + ", ContentType: " + att.getContentType() + ", FileName: " + att.getFileName());
                }
                
                // Get the first image attachment
                Attachment imageAttachment = attachments.stream()
                    .filter(att -> att.getContentType() != null && att.getContentType().startsWith("image/"))
                    .findFirst()
                    .orElse(null);
                
                if (imageAttachment != null) {
                    String imageUrl = "/api/files/" + imageAttachment.getId();
                    equipment.setImageUrl(imageUrl);
                    System.out.println("DEBUG: Set imageUrl for equipment " + equipment.getId() + " to: " + imageUrl);
                } else {
                    System.out.println("DEBUG: No image attachments found for equipment " + equipment.getId());
                }
            } else {
                System.out.println("DEBUG: No attachments found for equipment " + equipment.getId());
            }
        } catch (Exception e) {
            // Log error but don't fail the entire request
            System.err.println("Error loading image for equipment " + equipment.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}
