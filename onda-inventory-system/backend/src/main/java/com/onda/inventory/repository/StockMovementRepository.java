package com.onda.inventory.repository;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.StockMovement;
import com.onda.inventory.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {
    
    List<StockMovement> findByEquipmentOrderByMovementDateDesc(Equipment equipment);
    
    List<StockMovement> findByMovementTypeOrderByMovementDateDesc(StockMovement.MovementType movementType);
    
    List<StockMovement> findByPerformedByOrderByMovementDateDesc(User performedBy);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.equipment.id = :equipmentId ORDER BY sm.movementDate DESC")
    Page<StockMovement> findByEquipmentIdOrderByMovementDateDesc(@Param("equipmentId") Long equipmentId, Pageable pageable);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.movementDate BETWEEN :startDate AND :endDate ORDER BY sm.movementDate DESC")
    List<StockMovement> findByMovementDateBetween(@Param("startDate") LocalDateTime startDate, 
                                                 @Param("endDate") LocalDateTime endDate);
    
    @Query("SELECT COUNT(sm) FROM StockMovement sm WHERE sm.movementType = :movementType")
    long countByMovementType(@Param("movementType") StockMovement.MovementType movementType);
    
    @Query("SELECT sm FROM StockMovement sm WHERE sm.fromUser = :user OR sm.toUser = :user ORDER BY sm.movementDate DESC")
    List<StockMovement> findByFromUserOrToUser(@Param("user") User user);
    
    @Query("SELECT sm FROM StockMovement sm WHERE " +
           "(LOWER(sm.equipment.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sm.equipment.assetTag) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(sm.reason) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<StockMovement> findBySearchTerm(@Param("search") String search, Pageable pageable);
}
