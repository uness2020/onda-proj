package com.onda.inventory.controller;

import com.onda.inventory.dto.EquipmentDTO;
import com.onda.inventory.entity.Equipment;
import com.onda.inventory.security.CustomUserDetails;
import com.onda.inventory.service.EquipmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/equipment")
@CrossOrigin(origins = "*", maxAge = 3600)
public class EquipmentController {
    
    @Autowired
    private EquipmentService equipmentService;
    
    @GetMapping
    public ResponseEntity<Page<EquipmentDTO>> getAllEquipment(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Equipment> equipmentPage = equipmentService.getAllEquipment(pageable);
        Page<EquipmentDTO> equipmentDTOPage = equipmentPage.map(EquipmentDTO::new);
        return ResponseEntity.ok(equipmentDTOPage);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Equipment> getEquipmentById(@PathVariable Long id) {
        return equipmentService.getEquipmentById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/asset-tag/{assetTag}")
    public ResponseEntity<Equipment> getEquipmentByAssetTag(@PathVariable String assetTag) {
        return equipmentService.getEquipmentByAssetTag(assetTag)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Equipment>> getEquipmentByStatus(@PathVariable Equipment.Status status) {
        List<Equipment> equipment = equipmentService.getEquipmentByStatus(status);
        return ResponseEntity.ok(equipment);
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Equipment>> getEquipmentByCategory(@PathVariable Long categoryId) {
        List<Equipment> equipment = equipmentService.getEquipmentByCategory(categoryId);
        return ResponseEntity.ok(equipment);
    }
    
    @GetMapping("/assigned-to/{userId}")
    public ResponseEntity<List<Equipment>> getEquipmentByAssignedUser(@PathVariable Long userId) {
        List<Equipment> equipment = equipmentService.getEquipmentByAssignedUser(userId);
        return ResponseEntity.ok(equipment);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<Equipment>> searchEquipment(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Equipment> equipment = equipmentService.searchEquipment(q, pageable);
        return ResponseEntity.ok(equipment);
    }
    
    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Equipment> createEquipment(@Valid @RequestBody Equipment equipment, 
                                                   Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Equipment createdEquipment = equipmentService.createEquipment(equipment, userDetails.getId());
        return ResponseEntity.ok(createdEquipment);
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<?> updateEquipment(@PathVariable Long id, 
                                               @Valid @RequestBody Map<String, Object> equipmentData,
                                               Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Equipment updatedEquipment = equipmentService.updateEquipmentWithAssignment(id, equipmentData, userDetails.getId());
            return ResponseEntity.ok(updatedEquipment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    
    @PostMapping("/{id}/assign/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Equipment> assignEquipment(@PathVariable Long id, 
                                                   @PathVariable Long userId,
                                                   Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Equipment assignedEquipment = equipmentService.assignEquipment(id, userId, userDetails.getId());
            return ResponseEntity.ok(assignedEquipment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PostMapping("/{id}/unassign")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Equipment> unassignEquipment(@PathVariable Long id, 
                                                     Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Equipment unassignedEquipment = equipmentService.unassignEquipment(id, userDetails.getId());
            return ResponseEntity.ok(unassignedEquipment);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteEquipment(@PathVariable Long id, Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            equipmentService.deleteEquipment(id, userDetails.getId());
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/warranty/expiring")
    public ResponseEntity<List<Equipment>> getWarrantyExpiringEquipment(
            @RequestParam(defaultValue = "30") int days) {
        List<Equipment> equipment = equipmentService.getWarrantyExpiringEquipment(days);
        return ResponseEntity.ok(equipment);
    }
    
    @GetMapping("/warranty/expired")
    public ResponseEntity<List<Equipment>> getExpiredWarrantyEquipment() {
        List<Equipment> equipment = equipmentService.getExpiredWarrantyEquipment();
        return ResponseEntity.ok(equipment);
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getEquipmentStats() {
        Map<String, Long> stats = Map.of(
            "available", equipmentService.getEquipmentCountByStatus(Equipment.Status.AVAILABLE),
            "assigned", equipmentService.getEquipmentCountByStatus(Equipment.Status.ASSIGNED),
            "in_repair", equipmentService.getEquipmentCountByStatus(Equipment.Status.IN_REPAIR),
            "obsolete", equipmentService.getEquipmentCountByStatus(Equipment.Status.OBSOLETE),
            "disposed", equipmentService.getEquipmentCountByStatus(Equipment.Status.DISPOSED)
        );
        return ResponseEntity.ok(stats);
    }
}
