package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.EquipmentHistory;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.EquipmentHistoryRepository;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class EquipmentHistoryService {

    private final EquipmentHistoryRepository equipmentHistoryRepository;
    private final EquipmentRepository equipmentRepository;
    private final UserRepository userRepository;

    public void logEquipmentChange(Long equipmentId, String action, String field, 
                                 String oldValue, String newValue, String changedBy) {
        try {
            Equipment equipment = equipmentRepository.findById(equipmentId)
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
            
            User user = userRepository.findByUsername(changedBy)
                .orElseThrow(() -> new RuntimeException("User not found"));

            EquipmentHistory history = new EquipmentHistory();
            history.setEquipment(equipment);
            history.setAction(action);
            history.setField(field);
            history.setOldValue(oldValue);
            history.setNewValue(newValue);
            history.setChangedBy(user);
            history.setChangedAt(LocalDateTime.now());

            equipmentHistoryRepository.save(history);
            log.info("Equipment history logged: {} - {} changed from '{}' to '{}'", 
                    equipment.getAssetTag(), field, oldValue, newValue);
        } catch (Exception e) {
            log.error("Failed to log equipment history for equipment {}: {}", equipmentId, e.getMessage());
        }
    }

    public void logEquipmentAssignment(Long equipmentId, String oldAssignee, String newAssignee, String changedBy) {
        logEquipmentChange(equipmentId, "ASSIGNMENT", "assigned_to", oldAssignee, newAssignee, changedBy);
    }

    public void logEquipmentStatusChange(Long equipmentId, String oldStatus, String newStatus, String changedBy) {
        logEquipmentChange(equipmentId, "STATUS_CHANGE", "status", oldStatus, newStatus, changedBy);
    }

    public void logEquipmentLocationChange(Long equipmentId, String oldLocation, String newLocation, String changedBy) {
        logEquipmentChange(equipmentId, "LOCATION_CHANGE", "location", oldLocation, newLocation, changedBy);
    }

    public void logEquipmentConditionChange(Long equipmentId, String oldCondition, String newCondition, String changedBy) {
        logEquipmentChange(equipmentId, "CONDITION_CHANGE", "condition_status", oldCondition, newCondition, changedBy);
    }

    public void logEquipmentCreation(Long equipmentId, String createdBy) {
        logEquipmentChange(equipmentId, "CREATED", "equipment", null, "Equipment created", createdBy);
    }

    public void logEquipmentUpdate(Long equipmentId, String field, String oldValue, String newValue, String updatedBy) {
        logEquipmentChange(equipmentId, "UPDATED", field, oldValue, newValue, updatedBy);
    }

    public void logEquipmentDeletion(Long equipmentId, String deletedBy) {
        logEquipmentChange(equipmentId, "DELETED", "equipment", "Active", "Deleted", deletedBy);
    }

    public Page<EquipmentHistory> getEquipmentHistory(Long equipmentId, Pageable pageable) {
        return equipmentHistoryRepository.findByEquipmentIdOrderByChangedAtDesc(equipmentId, pageable);
    }

    public Page<EquipmentHistory> getAllHistory(Pageable pageable) {
        return equipmentHistoryRepository.findAllByOrderByChangedAtDesc(pageable);
    }

    public Page<EquipmentHistory> getHistoryByUser(String username, Pageable pageable) {
        return equipmentHistoryRepository.findByChangedByUsernameOrderByChangedAtDesc(username, pageable);
    }

    public Page<EquipmentHistory> getHistoryByAction(String action, Pageable pageable) {
        return equipmentHistoryRepository.findByActionOrderByChangedAtDesc(action, pageable);
    }

    public Page<EquipmentHistory> getHistoryByDateRange(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        return equipmentHistoryRepository.findByChangedAtBetweenOrderByChangedAtDesc(startDate, endDate, pageable);
    }

    public List<EquipmentHistory> getRecentEquipmentHistory(Long equipmentId, int limit) {
        return equipmentHistoryRepository.findTop10ByEquipmentIdOrderByChangedAtDesc(equipmentId)
                .stream()
                .limit(limit)
                .toList();
    }

    public List<EquipmentHistory> getRecentSystemHistory(int limit) {
        return equipmentHistoryRepository.findTop20ByOrderByChangedAtDesc()
                .stream()
                .limit(limit)
                .toList();
    }

    public long getHistoryCountByEquipment(Long equipmentId) {
        return equipmentHistoryRepository.countByEquipmentId(equipmentId);
    }

    public long getHistoryCountByUser(String username) {
        return equipmentHistoryRepository.countByChangedByUsername(username);
    }

    public Optional<EquipmentHistory> getHistoryById(Long id) {
        return equipmentHistoryRepository.findById(id);
    }

    public void deleteHistoryById(Long id) {
        equipmentHistoryRepository.deleteById(id);
        log.info("Equipment history record deleted: {}", id);
    }

    public void deleteHistoryByEquipment(Long equipmentId) {
        equipmentHistoryRepository.deleteByEquipmentId(equipmentId);
        log.info("All history records deleted for equipment: {}", equipmentId);
    }
}
