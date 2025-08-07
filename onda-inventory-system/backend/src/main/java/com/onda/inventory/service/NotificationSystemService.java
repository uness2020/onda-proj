package com.onda.inventory.service;

import com.onda.inventory.entity.Equipment;
import com.onda.inventory.entity.Notification;
import com.onda.inventory.entity.Ticket;
import com.onda.inventory.entity.User;
import com.onda.inventory.repository.EquipmentRepository;
import com.onda.inventory.repository.NotificationRepository;
import com.onda.inventory.repository.TicketRepository;
import com.onda.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class NotificationSystemService {

    private final NotificationRepository notificationRepository;
    private final EquipmentRepository equipmentRepository;
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    // Ticket-related notifications
    @Async
    public void notifyTicketCreated(Ticket ticket) {
        try {
            // Notify all technicians and admins about new ticket
            List<User> techniciansAndAdmins = userRepository.findByRoleIn(
                List.of(User.Role.TECHNICIAN, User.Role.ADMIN)
            );

            for (User user : techniciansAndAdmins) {
                String message = String.format(
                    "New ticket created: %s - Priority: %s",
                    ticket.getTitle(),
                    ticket.getPriority()
                );
                
                notificationService.createNotification(
                    user.getId(),
                    "New Ticket Created",
                    message,
                    "TICKET_CREATED",
                    "TICKET",
                    ticket.getId()
                );
            }
            
            log.info("Ticket creation notifications sent for ticket: {}", ticket.getTicketNumber());
        } catch (Exception e) {
            log.error("Failed to send ticket creation notifications", e);
        }
    }

    @Async
    public void notifyTicketAssigned(Ticket ticket, User assignedTo) {
        try {
            String message = String.format(
                "Ticket assigned to you: %s - Priority: %s",
                ticket.getTitle(),
                ticket.getPriority()
            );
            
            notificationService.createNotification(
                assignedTo.getId(),
                "Ticket Assigned",
                message,
                "TICKET_ASSIGNED",
                "TICKET",
                ticket.getId()
            );
            
            log.info("Ticket assignment notification sent to user: {}", assignedTo.getUsername());
        } catch (Exception e) {
            log.error("Failed to send ticket assignment notification", e);
        }
    }

    @Async
    public void notifyTicketStatusChanged(Ticket ticket, String oldStatus, String newStatus) {
        try {
            // Notify reporter and assigned technician
            if (ticket.getReportedBy() != null) {
                String message = String.format(
                    "Ticket status updated: %s - Status changed from %s to %s",
                    ticket.getTitle(),
                    oldStatus,
                    newStatus
                );
                
                notificationService.createNotification(
                    ticket.getReportedBy().getId(),
                    "Ticket Status Changed",
                    message,
                    "TICKET_STATUS_CHANGED",
                    "TICKET",
                    ticket.getId()
                );
            }

            if (ticket.getAssignedTo() != null && 
                !ticket.getAssignedTo().equals(ticket.getReportedBy())) {
                String message = String.format(
                    "Assigned ticket status updated: %s - Status: %s",
                    ticket.getTitle(),
                    newStatus
                );
                
                notificationService.createNotification(
                    ticket.getAssignedTo().getId(),
                    "Ticket Status Changed",
                    message,
                    "TICKET_STATUS_CHANGED",
                    "TICKET",
                    ticket.getId()
                );
            }
            
            log.info("Ticket status change notifications sent for ticket: {}", ticket.getTicketNumber());
        } catch (Exception e) {
            log.error("Failed to send ticket status change notifications", e);
        }
    }

    @Async
    public void notifyTicketResolved(Ticket ticket) {
        try {
            if (ticket.getReportedBy() != null) {
                String message = String.format(
                    "Your ticket has been resolved: %s",
                    ticket.getTitle()
                );
                
                notificationService.createNotification(
                    ticket.getReportedBy().getId(),
                    "Ticket Resolved",
                    message,
                    "TICKET_RESOLVED",
                    "TICKET",
                    ticket.getId()
                );
            }
            
            log.info("Ticket resolution notification sent for ticket: {}", ticket.getTicketNumber());
        } catch (Exception e) {
            log.error("Failed to send ticket resolution notification", e);
        }
    }

    // Equipment-related notifications
    @Async
    public void notifyEquipmentAssigned(Equipment equipment, User assignedTo) {
        try {
            String message = String.format(
                "Equipment assigned to you: %s (%s)",
                equipment.getName(),
                equipment.getAssetTag()
            );
            
            notificationService.createNotification(
                assignedTo.getId(),
                "Equipment Assigned",
                message,
                "EQUIPMENT_ASSIGNED",
                "EQUIPMENT",
                equipment.getId()
            );
            
            log.info("Equipment assignment notification sent to user: {}", assignedTo.getUsername());
        } catch (Exception e) {
            log.error("Failed to send equipment assignment notification", e);
        }
    }

    @Async
    public void notifyEquipmentStatusChanged(Equipment equipment, String oldStatus, String newStatus) {
        try {
            if (equipment.getAssignedTo() != null) {
                String message = String.format(
                    "Status of your assigned equipment changed: %s (%s) - Status: %s",
                    equipment.getName(),
                    equipment.getAssetTag(),
                    newStatus
                );
                
                notificationService.createNotification(
                    equipment.getAssignedTo().getId(),
                    "Equipment Status Changed",
                    message,
                    "EQUIPMENT_STATUS_CHANGED",
                    "EQUIPMENT",
                    equipment.getId()
                );
            }
            
            log.info("Equipment status change notification sent for equipment: {}", equipment.getAssetTag());
        } catch (Exception e) {
            log.error("Failed to send equipment status change notification", e);
        }
    }

    // Stock and warranty alerts
    @Scheduled(cron = "0 0 9 * * MON") // Every Monday at 9 AM
    public void checkWarrantyExpirations() {
        try {
            LocalDate thirtyDaysFromNow = LocalDate.now().plusDays(30);
            List<Equipment> expiringEquipment = equipmentRepository.findByWarrantyExpiryBetween(
                LocalDate.now(),
                thirtyDaysFromNow
            );

            if (!expiringEquipment.isEmpty()) {
                List<User> adminsAndTechnicians = userRepository.findByRoleIn(
                    List.of(User.Role.ADMIN, User.Role.TECHNICIAN)
                );

                for (User user : adminsAndTechnicians) {
                    String message = String.format(
                        "Warranty Alert: %d equipment items have warranties expiring within 30 days",
                        expiringEquipment.size()
                    );
                    
                    notificationService.createNotification(
                        user.getId(),
                        "Warranty Expiry Alert",
                        message,
                        "WARRANTY_EXPIRY_ALERT",
                        "EQUIPMENT",
                        null
                    );
                }
            }
            
            log.info("Warranty expiration check completed. Found {} expiring items", expiringEquipment.size());
        } catch (Exception e) {
            log.error("Failed to check warranty expirations", e);
        }
    }

    @Scheduled(cron = "0 0 8 * * *") // Daily at 8 AM
    public void checkCriticalTickets() {
        try {
            List<Ticket> criticalTickets = ticketRepository.findByPriorityAndStatusNot(
                Ticket.Priority.CRITICAL,
                Ticket.Status.CLOSED
            );

            List<Ticket> oldHighPriorityTickets = ticketRepository.findOldHighPriorityTickets(
                LocalDateTime.now().minusDays(3)
            );

            if (!criticalTickets.isEmpty() || !oldHighPriorityTickets.isEmpty()) {
                List<User> admins = userRepository.findByRole(User.Role.ADMIN);

                for (User admin : admins) {
                    if (!criticalTickets.isEmpty()) {
                        String message = String.format(
                            "Critical Tickets Alert: %d critical tickets require immediate attention",
                            criticalTickets.size()
                        );
                        
                        notificationService.createNotification(
                            admin.getId(),
                            "Critical Ticket Alert",
                            message,
                            "CRITICAL_TICKET_ALERT",
                            "TICKET",
                            null
                        );
                    }

                    if (!oldHighPriorityTickets.isEmpty()) {
                        String message = String.format(
                            "Overdue Tickets Alert: %d high priority tickets are older than 3 days",
                            oldHighPriorityTickets.size()
                        );
                        
                        notificationService.createNotification(
                            admin.getId(),
                            "Overdue Tickets Alert",
                            message,
                            "OVERDUE_TICKETS",
                            "TICKET",
                            null
                        );
                    }
                }
            }
            
            log.info("Critical tickets check completed. Found {} critical and {} overdue tickets", 
                    criticalTickets.size(), oldHighPriorityTickets.size());
        } catch (Exception e) {
            log.error("Failed to check critical tickets", e);
        }
    }

    @Scheduled(cron = "0 0 10 1 * *") // First day of every month at 10 AM
    public void generateMonthlyReport() {
        try {
            List<User> admins = userRepository.findByRole(User.Role.ADMIN);
            
            for (User admin : admins) {
                String message = "Monthly system report is ready for review. Check the Reports section for detailed analytics.";
                
                notificationService.createNotification(
                    admin.getId(),
                    "Monthly Report Available",
                    message,
                    "MONTHLY_REPORT",
                    "REPORT",
                    null
                );
            }
            
            log.info("Monthly report notifications sent to administrators");
        } catch (Exception e) {
            log.error("Failed to send monthly report notifications", e);
        }
    }

    // Cleanup old notifications
    @Scheduled(cron = "0 0 2 * * *") // Daily at 2 AM
    public void cleanupOldNotifications() {
        try {
            LocalDateTime cutoffDate = LocalDateTime.now().minusDays(30);
            notificationRepository.deleteByCreatedAtBefore(cutoffDate);
            
            log.info("Cleaned up old notifications");
        } catch (Exception e) {
            log.error("Failed to cleanup old notifications", e);
        }
    }
}
