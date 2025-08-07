package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.Ticket;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.TicketRepository;
import com.onda.inventory.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {
    
    @Autowired
    private TicketRepository ticketRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EquipmentRepository equipmentRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
    
    public Page<Ticket> getAllTickets(Pageable pageable) {
        return ticketRepository.findAll(pageable);
    }
    
    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }
    
    public Optional<Ticket> getTicketByNumber(String ticketNumber) {
        return ticketRepository.findByTicketNumber(ticketNumber);
    }
    
    public List<Ticket> getTicketsByStatus(Ticket.Status status) {
        return ticketRepository.findByStatus(status);
    }
    
    public List<Ticket> getTicketsByPriority(Ticket.Priority priority) {
        return ticketRepository.findByPriority(priority);
    }
    
    public List<Ticket> getTicketsByReporter(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(ticketRepository::findByReportedBy).orElse(List.of());
    }
    
    public List<Ticket> getTicketsByAssignee(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(ticketRepository::findByAssignedTo).orElse(List.of());
    }
    
    public List<Ticket> getOpenTickets() {
        return ticketRepository.findOpenTickets();
    }
    
    public List<Ticket> getOpenTicketsByAssignee(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        return user.map(ticketRepository::findOpenTicketsByAssignedTo).orElse(List.of());
    }
    
    public Page<Ticket> searchTickets(String searchTerm, Pageable pageable) {
        return ticketRepository.findBySearchTerm(searchTerm, pageable);
    }
    
    public Ticket createTicket(Ticket ticket, Long reportedById) {
        User reporter = userRepository.findById(reportedById)
            .orElseThrow(() -> new RuntimeException("Reporter not found with id: " + reportedById));
        
        // Generate ticket number
        String ticketNumber = generateTicketNumber();
        ticket.setTicketNumber(ticketNumber);
        ticket.setReportedBy(reporter);
        
        // Validate equipment if provided
        if (ticket.getEquipment() != null && ticket.getEquipment().getId() != null) {
            Equipment equipment = equipmentRepository.findById(ticket.getEquipment().getId())
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
            ticket.setEquipment(equipment);
        }
        
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Send notification to admins and technicians about new ticket
        List<User> technicians = userRepository.findActiveUsersByRole(User.Role.TECHNICIAN);
        List<User> admins = userRepository.findActiveUsersByRole(User.Role.ADMIN);
        
        String notificationMessage = String.format(
            "New ticket #%s created by %s: %s", 
            savedTicket.getTicketNumber(), 
            reporter.getFullName(), 
            savedTicket.getTitle()
        );
        
        technicians.forEach(tech -> 
            notificationService.createNotification(
                tech.getId(), 
                "New Ticket Created", 
                notificationMessage, 
                "INFO", 
                "TICKET", 
                savedTicket.getId()
            )
        );
        
        admins.forEach(admin -> 
            notificationService.createNotification(
                admin.getId(), 
                "New Ticket Created", 
                notificationMessage, 
                "INFO", 
                "TICKET", 
                savedTicket.getId()
            )
        );
        
        return savedTicket;
    }
    
    public Ticket updateTicket(Long id, Ticket ticketDetails, Long updatedById) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        // Store old status for notification purposes
        Ticket.Status oldStatus = ticket.getStatus();
        
        // Update fields
        ticket.setTitle(ticketDetails.getTitle());
        ticket.setDescription(ticketDetails.getDescription());
        ticket.setPriority(ticketDetails.getPriority());
        
        // Handle status change
        if (ticketDetails.getStatus() != null && !ticketDetails.getStatus().equals(oldStatus)) {
            ticket.setStatus(ticketDetails.getStatus());
            
            if (ticketDetails.getStatus() == Ticket.Status.RESOLVED) {
                ticket.setResolvedAt(LocalDateTime.now());
                ticket.setResolutionNotes(ticketDetails.getResolutionNotes());
            }
        }
        
        // Update equipment if provided
        if (ticketDetails.getEquipment() != null && ticketDetails.getEquipment().getId() != null) {
            Equipment equipment = equipmentRepository.findById(ticketDetails.getEquipment().getId())
                .orElseThrow(() -> new RuntimeException("Equipment not found"));
            ticket.setEquipment(equipment);
        }
        
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Send notification about status change
        if (!oldStatus.equals(savedTicket.getStatus())) {
            String message = String.format(
                "Ticket #%s status changed from %s to %s", 
                savedTicket.getTicketNumber(), 
                oldStatus, 
                savedTicket.getStatus()
            );
            
            // Notify reporter
            notificationService.createNotification(
                savedTicket.getReportedBy().getId(), 
                "Ticket Status Updated", 
                message, 
                "INFO", 
                "TICKET", 
                savedTicket.getId()
            );
            
            // Notify assignee if different from reporter
            if (savedTicket.getAssignedTo() != null && 
                !savedTicket.getAssignedTo().getId().equals(savedTicket.getReportedBy().getId())) {
                notificationService.createNotification(
                    savedTicket.getAssignedTo().getId(), 
                    "Ticket Status Updated", 
                    message, 
                    "INFO", 
                    "TICKET", 
                    savedTicket.getId()
                );
            }
        }
        
        return savedTicket;
    }
    
    public Ticket assignTicket(Long ticketId, Long assigneeId, Long assignedById) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
        
        User assignee = userRepository.findById(assigneeId)
            .orElseThrow(() -> new RuntimeException("Assignee not found with id: " + assigneeId));
        
        // Check if assignee has appropriate role
        if (assignee.getRole() != User.Role.TECHNICIAN && assignee.getRole() != User.Role.ADMIN) {
            throw new RuntimeException("Only technicians and admins can be assigned to tickets");
        }
        
        User previousAssignee = ticket.getAssignedTo();
        ticket.setAssignedTo(assignee);
        
        // Update status if it's new
        if (ticket.getStatus() == Ticket.Status.NEW) {
            ticket.setStatus(Ticket.Status.IN_PROGRESS);
        }
        
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Send notification to new assignee
        notificationService.createNotification(
            assignee.getId(), 
            "Ticket Assigned", 
            String.format("Ticket #%s has been assigned to you: %s", 
                savedTicket.getTicketNumber(), savedTicket.getTitle()), 
            "INFO", 
            "TICKET", 
            savedTicket.getId()
        );
        
        // Send notification to previous assignee if there was one
        if (previousAssignee != null && !previousAssignee.getId().equals(assignee.getId())) {
            notificationService.createNotification(
                previousAssignee.getId(), 
                "Ticket Reassigned", 
                String.format("Ticket #%s has been reassigned to %s", 
                    savedTicket.getTicketNumber(), assignee.getFullName()), 
                "INFO", 
                "TICKET", 
                savedTicket.getId()
            );
        }
        
        return savedTicket;
    }
    
    public Ticket resolveTicket(Long ticketId, String resolutionNotes, Long resolvedById) {
        Ticket ticket = ticketRepository.findById(ticketId)
            .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + ticketId));
        
        ticket.setStatus(Ticket.Status.RESOLVED);
        ticket.setResolvedAt(LocalDateTime.now());
        ticket.setResolutionNotes(resolutionNotes);
        
        Ticket savedTicket = ticketRepository.save(ticket);
        
        // Send notification to reporter
        notificationService.createNotification(
            savedTicket.getReportedBy().getId(), 
            "Ticket Resolved", 
            String.format("Your ticket #%s has been resolved: %s", 
                savedTicket.getTicketNumber(), savedTicket.getTitle()), 
            "SUCCESS", 
            "TICKET", 
            savedTicket.getId()
        );
        
        return savedTicket;
    }
    
    public void deleteTicket(Long id) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Ticket not found with id: " + id));
        
        ticketRepository.delete(ticket);
    }
    
    public long getTicketCountByStatus(Ticket.Status status) {
        return ticketRepository.countByStatus(status);
    }
    
    public long getOpenTicketCountByPriority(Ticket.Priority priority) {
        return ticketRepository.countOpenTicketsByPriority(priority);
    }
    
    public List<Ticket> getTicketsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return ticketRepository.findByCreatedAtBetween(startDate, endDate);
    }
    
    private String generateTicketNumber() {
        String prefix = "TK";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        
        // Get count of tickets created today
        LocalDateTime startOfDay = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime endOfDay = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        long todayCount = ticketRepository.findByCreatedAtBetween(startOfDay, endOfDay).size();
        
        String sequence = String.format("%03d", todayCount + 1);
        
        return prefix + timestamp + sequence;
    }
}
