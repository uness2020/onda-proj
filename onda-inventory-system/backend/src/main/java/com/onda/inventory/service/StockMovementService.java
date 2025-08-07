package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.StockMovement;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.StockMovementRepository;
import com.onda.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StockMovementService {
    
    @Autowired
    private StockMovementRepository stockMovementRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public List<StockMovement> getAllMovements() {
        return stockMovementRepository.findAll();
    }
    
    public Page<StockMovement> getAllMovements(Pageable pageable) {
        return stockMovementRepository.findAll(pageable);
    }
    
    public Optional<StockMovement> getMovementById(Long id) {
        return stockMovementRepository.findById(id);
    }
    
    public List<StockMovement> getMovementsByEquipment(Long equipmentId) {
        Optional<Equipment> equipment = equipmentRepository.findById(equipmentId);
        return equipment.map(stockMovementRepository::findByEquipmentOrderByMovementDateDesc)
                      .orElse(List.of());
    }
    
    public List<StockMovement> getMovementsByType(StockMovement.MovementType movementType) {
        return stockMovementRepository.findByMovementTypeOrderByMovementDateDesc(movementType);
    }
    
    public List<StockMovement> getMovementsByUser(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(stockMovementRepository::findByPerformedByOrderByMovementDateDesc)
                  .orElse(List.of());
    }
    
    public List<StockMovement> getMovementsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return stockMovementRepository.findByMovementDateBetween(startDate, endDate);
    }
    
    public Page<StockMovement> searchMovements(String searchTerm, Pageable pageable) {
        return stockMovementRepository.findBySearchTerm(searchTerm, pageable);
    }
    
    public StockMovement recordEntry(Long equipmentId, String toLocation, String reason, 
                                   String notes, Long performedById) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User performedBy = userRepository.findById(performedById)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + performedById));
        
        StockMovement movement = new StockMovement();
        movement.setEquipment(equipment);
        movement.setMovementType(StockMovement.MovementType.ENTRY);
        movement.setToLocation(toLocation);
        movement.setReason(reason);
        movement.setNotes(notes);
        movement.setPerformedBy(performedBy);
        movement.setQuantity(1);
        
        // Update equipment status and location
        equipment.setStatus(Equipment.Status.AVAILABLE);
        equipment.setLocation(toLocation);
        equipmentRepository.save(equipment);
        
        StockMovement savedMovement = stockMovementRepository.save(movement);
        
        // Send notification
        notificationService.createNotification(
            performedById,
            "Stock Entry Recorded",
            String.format("Equipment %s (%s) has been entered into stock at %s", 
                equipment.getName(), equipment.getAssetTag(), toLocation),
            "SUCCESS",
            "STOCK",
            savedMovement.getId()
        );
        
        return savedMovement;
    }
    
    public StockMovement recordExit(Long equipmentId, String fromLocation, String reason, 
                                  String notes, Long performedById) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User performedBy = userRepository.findById(performedById)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + performedById));
        
        if (equipment.getStatus() != Equipment.Status.AVAILABLE) {
            throw new RuntimeException("Equipment is not available for exit");
        }
        
        StockMovement movement = new StockMovement();
        movement.setEquipment(equipment);
        movement.setMovementType(StockMovement.MovementType.EXIT);
        movement.setFromLocation(fromLocation);
        movement.setReason(reason);
        movement.setNotes(notes);
        movement.setPerformedBy(performedBy);
        movement.setQuantity(1);
        
        // Update equipment status
        equipment.setStatus(Equipment.Status.DISPOSED); // Or another appropriate status
        equipmentRepository.save(equipment);
        
        StockMovement savedMovement = stockMovementRepository.save(movement);
        
        // Send notification
        notificationService.createNotification(
            performedById,
            "Stock Exit Recorded",
            String.format("Equipment %s (%s) has been removed from stock", 
                equipment.getName(), equipment.getAssetTag()),
            "WARNING",
            "STOCK",
            savedMovement.getId()
        );
        
        return savedMovement;
    }
    
    public StockMovement recordTransfer(Long equipmentId, String fromLocation, String toLocation, 
                                      String reason, String notes, Long performedById) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User performedBy = userRepository.findById(performedById)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + performedById));
        
        StockMovement movement = new StockMovement();
        movement.setEquipment(equipment);
        movement.setMovementType(StockMovement.MovementType.TRANSFER);
        movement.setFromLocation(fromLocation);
        movement.setToLocation(toLocation);
        movement.setReason(reason);
        movement.setNotes(notes);
        movement.setPerformedBy(performedBy);
        movement.setQuantity(1);
        
        // Update equipment location
        equipment.setLocation(toLocation);
        equipmentRepository.save(equipment);
        
        StockMovement savedMovement = stockMovementRepository.save(movement);
        
        // Send notification
        notificationService.createNotification(
            performedById,
            "Stock Transfer Recorded",
            String.format("Equipment %s (%s) has been transferred from %s to %s", 
                equipment.getName(), equipment.getAssetTag(), fromLocation, toLocation),
            "INFO",
            "STOCK",
            savedMovement.getId()
        );
        
        return savedMovement;
    }
    
    public StockMovement recordAssignment(Long equipmentId, Long fromUserId, Long toUserId, 
                                        String reason, String notes, Long performedById) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User performedBy = userRepository.findById(performedById)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + performedById));
        
        User toUser = userRepository.findById(toUserId)
            .orElseThrow(() -> new RuntimeException("To user not found with id: " + toUserId));
        
        User fromUser = null;
        if (fromUserId != null) {
            fromUser = userRepository.findById(fromUserId)
                .orElseThrow(() -> new RuntimeException("From user not found with id: " + fromUserId));
        }
        
        StockMovement movement = new StockMovement();
        movement.setEquipment(equipment);
        movement.setMovementType(StockMovement.MovementType.ASSIGNMENT);
        movement.setFromUser(fromUser);
        movement.setToUser(toUser);
        movement.setReason(reason);
        movement.setNotes(notes);
        movement.setPerformedBy(performedBy);
        movement.setQuantity(1);
        
        // Update equipment assignment
        equipment.setAssignedTo(toUser);
        equipment.setStatus(Equipment.Status.ASSIGNED);
        equipmentRepository.save(equipment);
        
        StockMovement savedMovement = stockMovementRepository.save(movement);
        
        // Send notifications
        notificationService.createNotification(
            toUserId,
            "Equipment Assigned",
            String.format("Equipment %s (%s) has been assigned to you", 
                equipment.getName(), equipment.getAssetTag()),
            "INFO",
            "STOCK",
            savedMovement.getId()
        );
        
        if (fromUser != null) {
            notificationService.createNotification(
                fromUserId,
                "Equipment Reassigned",
                String.format("Equipment %s (%s) has been reassigned to %s", 
                    equipment.getName(), equipment.getAssetTag(), toUser.getFullName()),
                "INFO",
                "STOCK",
                savedMovement.getId()
            );
        }
        
        return savedMovement;
    }
    
    public StockMovement recordReturn(Long equipmentId, Long fromUserId, String toLocation, 
                                    String reason, String notes, Long performedById) {
        Equipment equipment = equipmentRepository.findById(equipmentId)
            .orElseThrow(() -> new RuntimeException("Equipment not found with id: " + equipmentId));
        
        User performedBy = userRepository.findById(performedById)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + performedById));
        
        User fromUser = userRepository.findById(fromUserId)
            .orElseThrow(() -> new RuntimeException("From user not found with id: " + fromUserId));
        
        StockMovement movement = new StockMovement();
        movement.setEquipment(equipment);
        movement.setMovementType(StockMovement.MovementType.RETURN);
        movement.setFromUser(fromUser);
        movement.setToLocation(toLocation);
        movement.setReason(reason);
        movement.setNotes(notes);
        movement.setPerformedBy(performedBy);
        movement.setQuantity(1);
        
        // Update equipment status and location
        equipment.setAssignedTo(null);
        equipment.setStatus(Equipment.Status.AVAILABLE);
        equipment.setLocation(toLocation);
        equipmentRepository.save(equipment);
        
        StockMovement savedMovement = stockMovementRepository.save(movement);
        
        // Send notification
        notificationService.createNotification(
            fromUserId,
            "Equipment Returned",
            String.format("Equipment %s (%s) has been returned to stock", 
                equipment.getName(), equipment.getAssetTag()),
            "INFO",
            "STOCK",
            savedMovement.getId()
        );
        
        return savedMovement;
    }
    
    public long getMovementCountByType(StockMovement.MovementType movementType) {
        return stockMovementRepository.countByMovementType(movementType);
    }
    
    public void deleteMovement(Long id) {
        StockMovement movement = stockMovementRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Stock movement not found with id: " + id));
        
        stockMovementRepository.delete(movement);
    }
}
