package com.onda.inventory.repository;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.EquipmentHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface EquipmentHistoryRepository extends JpaRepository<EquipmentHistory, Long> {
    
    List<EquipmentHistory> findByEquipmentOrderByChangedAtDesc(Equipment equipment);
    
    Page<EquipmentHistory> findByEquipmentOrderByChangedAtDesc(Equipment equipment, Pageable pageable);
    
    Page<EquipmentHistory> findByEquipmentIdOrderByChangedAtDesc(Long equipmentId, Pageable pageable);
    
    Page<EquipmentHistory> findAllByOrderByChangedAtDesc(Pageable pageable);
    
    Page<EquipmentHistory> findByChangedByUsernameOrderByChangedAtDesc(String username, Pageable pageable);
    
    Page<EquipmentHistory> findByActionOrderByChangedAtDesc(String action, Pageable pageable);
    
    Page<EquipmentHistory> findByChangedAtBetweenOrderByChangedAtDesc(
        LocalDateTime startDate, 
        LocalDateTime endDate, 
        Pageable pageable
    );
    
    List<EquipmentHistory> findTop10ByEquipmentIdOrderByChangedAtDesc(Long equipmentId);
    
    List<EquipmentHistory> findTop20ByOrderByChangedAtDesc();
    
    long countByEquipmentId(Long equipmentId);
    
    long countByChangedByUsername(String username);
    
    @Modifying
    @Query("DELETE FROM EquipmentHistory eh WHERE eh.equipment.id = :equipmentId")
    void deleteByEquipmentId(@Param("equipmentId") Long equipmentId);
    
    @Query("SELECT eh FROM EquipmentHistory eh WHERE eh.equipment.id = :equipmentId ORDER BY eh.changedAt DESC")
    List<EquipmentHistory> findByEquipmentIdOrderByChangedAtDesc(@Param("equipmentId") Long equipmentId);
    
    @Query("SELECT eh FROM EquipmentHistory eh WHERE eh.changedAt BETWEEN :startDate AND :endDate ORDER BY eh.changedAt DESC")
    List<EquipmentHistory> findByChangedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                                 @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT eh FROM EquipmentHistory eh WHERE eh.action = :action ORDER BY eh.changedAt DESC")
    List<EquipmentHistory> findByAction(@Param("action") String action);
}
