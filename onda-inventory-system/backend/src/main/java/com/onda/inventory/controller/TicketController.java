package com.onda.inventory.controller;

import com.onda.inventory.entity.Ticket;
import com.onda.inventory.security.CustomUserDetails;
import com.onda.inventory.service.TicketService;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tickets")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TicketController {
    
    @Autowired
    private TicketService ticketService;
    
    @GetMapping
    public ResponseEntity<Page<Ticket>> getAllTickets(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        
        Sort sort = sortDir.equalsIgnoreCase("desc") ? 
            Sort.by(sortBy).descending() : Sort.by(sortBy).ascending();
        Pageable pageable = PageRequest.of(page, size, sort);
        
        Page<Ticket> tickets = ticketService.getAllTickets(pageable);
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/number/{ticketNumber}")
    public ResponseEntity<Ticket> getTicketByNumber(@PathVariable String ticketNumber) {
        return ticketService.getTicketByNumber(ticketNumber)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Ticket>> getTicketsByStatus(@PathVariable Ticket.Status status) {
        List<Ticket> tickets = ticketService.getTicketsByStatus(status);
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Ticket>> getTicketsByPriority(@PathVariable Ticket.Priority priority) {
        List<Ticket> tickets = ticketService.getTicketsByPriority(priority);
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/my-tickets")
    public ResponseEntity<List<Ticket>> getMyTickets(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<Ticket> tickets = ticketService.getTicketsByReporter(userDetails.getId());
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/assigned-to-me")
    public ResponseEntity<List<Ticket>> getTicketsAssignedToMe(Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        List<Ticket> tickets = ticketService.getTicketsByAssignee(userDetails.getId());
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/open")
    public ResponseEntity<List<Ticket>> getOpenTickets() {
        List<Ticket> tickets = ticketService.getOpenTickets();
        return ResponseEntity.ok(tickets);
    }
    
    @GetMapping("/search")
    public ResponseEntity<Page<Ticket>> searchTickets(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size);
        Page<Ticket> tickets = ticketService.searchTickets(q, pageable);
        return ResponseEntity.ok(tickets);
    }
    
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@Valid @RequestBody Ticket ticket, 
                                             Authentication authentication) {
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        Ticket createdTicket = ticketService.createTicket(ticket, userDetails.getId());
        return ResponseEntity.ok(createdTicket);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Ticket> updateTicket(@PathVariable Long id, 
                                             @Valid @RequestBody Ticket ticketDetails,
                                             Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Ticket updatedTicket = ticketService.updateTicket(id, ticketDetails, userDetails.getId());
            return ResponseEntity.ok(updatedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @PostMapping("/{id}/assign/{userId}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Ticket> assignTicket(@PathVariable Long id, 
                                             @PathVariable Long userId,
                                             Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            Ticket assignedTicket = ticketService.assignTicket(id, userId, userDetails.getId());
            return ResponseEntity.ok(assignedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @PostMapping("/{id}/resolve")
    @PreAuthorize("hasRole('ADMIN') or hasRole('TECHNICIAN')")
    public ResponseEntity<Ticket> resolveTicket(@PathVariable Long id, 
                                              @RequestBody Map<String, String> request,
                                              Authentication authentication) {
        try {
            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
            String resolutionNotes = request.get("resolutionNotes");
            Ticket resolvedTicket = ticketService.resolveTicket(id, resolutionNotes, userDetails.getId());
            return ResponseEntity.ok(resolvedTicket);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteTicket(@PathVariable Long id) {
        try {
            ticketService.deleteTicket(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getTicketStats() {
        Map<String, Long> stats = Map.of(
            "new", ticketService.getTicketCountByStatus(Ticket.Status.NEW),
            "in_progress", ticketService.getTicketCountByStatus(Ticket.Status.IN_PROGRESS),
            "resolved", ticketService.getTicketCountByStatus(Ticket.Status.RESOLVED),
            "closed", ticketService.getTicketCountByStatus(Ticket.Status.CLOSED),
            "cancelled", ticketService.getTicketCountByStatus(Ticket.Status.CANCELLED),
            "critical_open", ticketService.getOpenTicketCountByPriority(Ticket.Priority.CRITICAL),
            "high_open", ticketService.getOpenTicketCountByPriority(Ticket.Priority.HIGH)
        );
        return ResponseEntity.ok(stats);
    }
}
