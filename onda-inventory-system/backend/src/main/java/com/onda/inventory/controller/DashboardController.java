package com.onda.inventory.controller;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.Ticket;
import com.onda.inventory.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@CrossOrigin(origins = "*", maxAge = 3600)
public class DashboardController {
    
    @Autowired
    private DashboardService dashboardService;
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getDashboardStats() {
        Map<String, Object> stats = dashboardService.getDashboardStats();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/alerts")
    public ResponseEntity<Map<String, Object>> getSystemAlerts() {
        Map<String, Object> alerts = dashboardService.getSystemAlerts();
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/warranty-alerts")
    public ResponseEntity<List<Equipment>> getWarrantyAlerts() {
        List<Equipment> alerts = dashboardService.getWarrantyAlerts();
        return ResponseEntity.ok(alerts);
    }
    
    @GetMapping("/expired-warranty")
    public ResponseEntity<List<Equipment>> getExpiredWarrantyEquipment() {
        List<Equipment> expired = dashboardService.getExpiredWarrantyEquipment();
        return ResponseEntity.ok(expired);
    }
    
    @GetMapping("/recent-tickets")
    public ResponseEntity<List<Ticket>> getRecentTickets(
            @RequestParam(defaultValue = "10") int limit) {
        List<Ticket> tickets = dashboardService.getRecentTickets(limit);
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/critical-tickets")
    public ResponseEntity<List<Ticket>> getCriticalTickets() {
        List<Ticket> tickets = dashboardService.getCriticalTickets();
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/trends")
    public ResponseEntity<Map<String, Object>> getMonthlyTrends() {
        Map<String, Object> trends = dashboardService.getMonthlyTrends();
        return ResponseEntity.ok(trends);
    }
    
    @GetMapping("/equipment-by-category")
    public ResponseEntity<Map<String, Object>> getEquipmentByCategory() {
        Map<String, Object> stats = dashboardService.getEquipmentByCategory();
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/tickets-by-priority")
    public ResponseEntity<Map<String, Object>> getTicketsByPriority() {
        Map<String, Object> stats = dashboardService.getTicketsByPriority();
        return ResponseEntity.ok(stats);
    }
}
