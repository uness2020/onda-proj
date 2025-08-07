package com.onda.inventory.controller;

import com.onda.inventory.entity.EquipmentHistory;
import com.onda.inventory.service.EquipmentHistoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/equipment-history")
@RequiredArgsConstructor
public class EquipmentHistoryController {

    private final EquipmentHistoryService equipmentHistoryService;

    @GetMapping("/equipment/{equipmentId}")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<EquipmentHistory>> getEquipmentHistory(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EquipmentHistory> history = equipmentHistoryService.getEquipmentHistory(equipmentId, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<EquipmentHistory>> getAllHistory(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EquipmentHistory> history = equipmentHistoryService.getAllHistory(pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/user/{username}")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<EquipmentHistory>> getHistoryByUser(
            @PathVariable String username,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EquipmentHistory> history = equipmentHistoryService.getHistoryByUser(username, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/action/{action}")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<EquipmentHistory>> getHistoryByAction(
            @PathVariable String action,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EquipmentHistory> history = equipmentHistoryService.getHistoryByAction(action, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Page<EquipmentHistory>> getHistoryByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<EquipmentHistory> history = equipmentHistoryService.getHistoryByDateRange(startDate, endDate, pageable);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/equipment/{equipmentId}/recent")
    @PreAuthorize("hasRole('USER') or hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<List<EquipmentHistory>> getRecentEquipmentHistory(
            @PathVariable Long equipmentId,
            @RequestParam(defaultValue = "5") int limit) {
        
        List<EquipmentHistory> history = equipmentHistoryService.getRecentEquipmentHistory(equipmentId, limit);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/recent")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<List<EquipmentHistory>> getRecentSystemHistory(
            @RequestParam(defaultValue = "10") int limit) {
        
        List<EquipmentHistory> history = equipmentHistoryService.getRecentSystemHistory(limit);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<EquipmentHistory> getHistoryById(@PathVariable Long id) {
        Optional<EquipmentHistory> history = equipmentHistoryService.getHistoryById(id);
        return history.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/equipment/{equipmentId}/count")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Long> getHistoryCountByEquipment(@PathVariable Long equipmentId) {
        long count = equipmentHistoryService.getHistoryCountByEquipment(equipmentId);
        return ResponseEntity.ok(count);
    }

    @GetMapping("/user/{username}/count")
    @PreAuthorize("hasRole('TECHNICIAN') or hasRole('ADMIN')")
    public ResponseEntity<Long> getHistoryCountByUser(@PathVariable String username) {
        long count = equipmentHistoryService.getHistoryCountByUser(username);
        return ResponseEntity.ok(count);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteHistoryById(@PathVariable Long id) {
        equipmentHistoryService.deleteHistoryById(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/equipment/{equipmentId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteHistoryByEquipment(@PathVariable Long equipmentId) {
        equipmentHistoryService.deleteHistoryByEquipment(equipmentId);
        return ResponseEntity.noContent().build();
    }
}
