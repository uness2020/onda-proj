package com.onda.inventory.repository;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EquipmentRepository extends JpaRepository<Equipment, Long> {
    
    Optional<Equipment> findByAssetTag(String assetTag);
    
    Optional<Equipment> findBySerialNumber(String serialNumber);
    
    boolean existsByAssetTag(String assetTag);
    
    boolean existsBySerialNumber(String serialNumber);
    
    List<Equipment> findByStatus(Equipment.Status status);
    
    List<Equipment> findByAssignedTo(User assignedTo);
    
    List<Equipment> findByCategoryId(Long categoryId);
    
    @Query("SELECT e FROM Equipment e WHERE e.status = :status")
    Page<Equipment> findByStatus(@Param("status") Equipment.Status status, Pageable pageable);
    
    @Query("SELECT e FROM Equipment e WHERE " +
           "(LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.assetTag) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.serialNumber) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.brand) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(e.model) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Equipment> findBySearchTerm(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT COUNT(e) FROM Equipment e WHERE e.status = :status")
    long countByStatus(@Param("status") Equipment.Status status);
    
    @Query("SELECT e FROM Equipment e WHERE e.warrantyExpiry BETWEEN :startDate AND :endDate")
    List<Equipment> findByWarrantyExpiryBetween(@Param("startDate") LocalDate startDate, 
                                               @Param("endDate") LocalDate endDate);
    
    @Query("SELECT e FROM Equipment e WHERE e.warrantyExpiry <= :date")
    List<Equipment> findByWarrantyExpired(@Param("date") LocalDate date);
    
    @Query("SELECT e FROM Equipment e WHERE e.category.id = :categoryId AND e.status = :status")
    List<Equipment> findByCategoryAndStatus(@Param("categoryId") Long categoryId, 
                                          @Param("status") Equipment.Status status);
}
