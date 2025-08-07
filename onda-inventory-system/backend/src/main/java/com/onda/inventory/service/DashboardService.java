package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.Ticket;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StockMovementRepository stockMovementRepository;
    
    @Autowired
    private CategoryRepository categoryRepository;
    
    public Map<String, Object> getDashboardStats() {
        Map<String, Object> stats = new HashMap<>();
        
        // Equipment statistics
        Map<String, Long> equipmentStats = new HashMap<>();
        equipmentStats.put("total", equipmentRepository.count());
        equipmentStats.put("available", equipmentRepository.countByStatus(Equipment.Status.AVAILABLE));
        equipmentStats.put("assigned", equipmentRepository.countByStatus(Equipment.Status.ASSIGNED));
        equipmentStats.put("in_repair", equipmentRepository.countByStatus(Equipment.Status.IN_REPAIR));
        equipmentStats.put("obsolete", equipmentRepository.countByStatus(Equipment.Status.OBSOLETE));
        equipmentStats.put("disposed", equipmentRepository.countByStatus(Equipment.Status.DISPOSED));
        stats.put("equipment", equipmentStats);
        
        // Ticket statistics
        Map<String, Long> ticketStats = new HashMap<>();
        ticketStats.put("total", ticketRepository.count());
        ticketStats.put("new", ticketRepository.countByStatus(Ticket.Status.NEW));
        ticketStats.put("in_progress", ticketRepository.countByStatus(Ticket.Status.IN_PROGRESS));
        ticketStats.put("resolved", ticketRepository.countByStatus(Ticket.Status.RESOLVED));
        ticketStats.put("closed", ticketRepository.countByStatus(Ticket.Status.CLOSED));
        ticketStats.put("critical_open", ticketRepository.countOpenTicketsByPriority(Ticket.Priority.CRITICAL));
        ticketStats.put("high_open", ticketRepository.countOpenTicketsByPriority(Ticket.Priority.HIGH));
        stats.put("tickets", ticketStats);
        
        // User statistics
        Map<String, Long> userStats = new HashMap<>();
        userStats.put("total", userRepository.count());
        userStats.put("active", (long) userRepository.findByIsActiveTrue().size());
        userStats.put("admins", userRepository.countActiveUsersByRole(User.Role.ADMIN));
        userStats.put("technicians", userRepository.countActiveUsersByRole(User.Role.TECHNICIAN));
        userStats.put("users", userRepository.countActiveUsersByRole(User.Role.USER));
        stats.put("users", userStats);
        
        // Category statistics
        stats.put("categories", categoryRepository.count());
        
        return stats;
    }
    
    public List<Equipment> getWarrantyAlerts() {
        // Get equipment with warranty expiring in next 30 days
        LocalDate endDate = LocalDate.now().plusDays(30);
        return equipmentRepository.findByWarrantyExpiryBetween(LocalDate.now(), endDate);
    }
    
    public List<Equipment> getExpiredWarrantyEquipment() {
        return equipmentRepository.findByWarrantyExpired(LocalDate.now());
    }
    
    public List<Ticket> getRecentTickets(int limit) {
        return ticketRepository.findAll().stream()
            .sorted((t1, t2) -> t2.getCreatedAt().compareTo(t1.getCreatedAt()))
            .limit(limit)
            .toList();
    }
    
    public List<Ticket> getCriticalTickets() {
        return ticketRepository.findByPriority(Ticket.Priority.CRITICAL)
            .stream()
            .filter(ticket -> ticket.getStatus() == Ticket.Status.NEW || 
                            ticket.getStatus() == Ticket.Status.IN_PROGRESS)
            .toList();
    }
    
    public Map<String, Object> getMonthlyTrends() {
        Map<String, Object> trends = new HashMap<>();
        
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfMonth = LocalDateTime.now().withDayOfMonth(
            LocalDateTime.now().toLocalDate().lengthOfMonth()).withHour(23).withMinute(59).withSecond(59);
        
        // Tickets created this month
        List<Ticket> monthlyTickets = ticketRepository.findByCreatedAtBetween(startOfMonth, endOfMonth);
        trends.put("tickets_this_month", monthlyTickets.size());
        
        // Stock movements this month
        var monthlyMovements = stockMovementRepository.findByMovementDateBetween(startOfMonth, endOfMonth);
        trends.put("stock_movements_this_month", monthlyMovements.size());
        
        return trends;
    }
    
    public Map<String, Object> getEquipmentByCategory() {
        Map<String, Object> categoryStats = new HashMap<>();
        
        categoryRepository.findAll().forEach(category -> {
            long count = category.getEquipment() != null ? category.getEquipment().size() : 0;
            categoryStats.put(category.getName(), count);
        });
        
        return categoryStats;
    }
    
    public Map<String, Object> getTicketsByPriority() {
        Map<String, Object> priorityStats = new HashMap<>();
        
        for (Ticket.Priority priority : Ticket.Priority.values()) {
            long count = ticketRepository.findByPriority(priority).size();
            priorityStats.put(priority.name().toLowerCase(), count);
        }
        
        return priorityStats;
    }
    
    public Map<String, Object> getSystemAlerts() {
        Map<String, Object> alerts = new HashMap<>();
        
        // Critical tickets
        List<Ticket> criticalTickets = getCriticalTickets();
        if (!criticalTickets.isEmpty()) {
            alerts.put("critical_tickets", Map.of(
                "count", criticalTickets.size(),
                "message", "You have " + criticalTickets.size() + " critical tickets requiring attention"
            ));
        }
        
        // Warranty expiring
        List<Equipment> expiringWarranty = getWarrantyAlerts();
        if (!expiringWarranty.isEmpty()) {
            alerts.put("warranty_expiring", Map.of(
                "count", expiringWarranty.size(),
                "message", expiringWarranty.size() + " equipment warranties are expiring within 30 days"
            ));
        }
        
        // Expired warranties
        List<Equipment> expiredWarranty = getExpiredWarrantyEquipment();
        if (!expiredWarranty.isEmpty()) {
            alerts.put("warranty_expired", Map.of(
                "count", expiredWarranty.size(),
                "message", expiredWarranty.size() + " equipment warranties have expired"
            ));
        }
        
        // Equipment in repair
        long equipmentInRepair = equipmentRepository.countByStatus(Equipment.Status.IN_REPAIR);
        if (equipmentInRepair > 0) {
            alerts.put("equipment_in_repair", Map.of(
                "count", equipmentInRepair,
                "message", equipmentInRepair + " equipment items are currently in repair"
            ));
        }
        
        return alerts;
    }
}
