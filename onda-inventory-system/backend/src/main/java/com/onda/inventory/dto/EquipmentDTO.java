package com.onda.inventory.dto;

import com.onda.inventory.entity.Equipment;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EquipmentDTO {
    private Long id;
    private String name;
    private String assetTag;
    private String description;
    private String categoryName;
    private Long categoryId;
    private String brand;
    private String model;
    private String serialNumber;
    private LocalDate purchaseDate;
    private BigDecimal purchasePrice;
    private String status;
    private String conditionStatus;
    private String location;
    private String assignedToUsername;
    private Long assignedToId;
    private String notes;
    private String imageUrl;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor from Equipment entity
    public EquipmentDTO(Equipment equipment) {
        this.id = equipment.getId();
        this.name = equipment.getName();
        this.assetTag = equipment.getAssetTag();
        this.description = equipment.getDescription();
        this.categoryName = equipment.getCategory() != null ? equipment.getCategory().getName() : null;
        this.categoryId = equipment.getCategory() != null ? equipment.getCategory().getId() : null;
        this.brand = equipment.getBrand();
        this.model = equipment.getModel();
        this.serialNumber = equipment.getSerialNumber();
        this.purchaseDate = equipment.getPurchaseDate();
        this.purchasePrice = equipment.getPurchasePrice();
        this.status = equipment.getStatus() != null ? equipment.getStatus().toString() : null;
        this.conditionStatus = equipment.getConditionStatus() != null ? equipment.getConditionStatus().toString() : null;
        this.location = equipment.getLocation();
        this.assignedToUsername = equipment.getAssignedTo() != null ? equipment.getAssignedTo().getUsername() : null;
        this.assignedToId = equipment.getAssignedTo() != null ? equipment.getAssignedTo().getId() : null;
        this.notes = equipment.getNotes();
        this.imageUrl = equipment.getImageUrl();
        this.createdAt = equipment.getCreatedAt();
        this.updatedAt = equipment.getUpdatedAt();
    }
}
