package com.onda.inventory.repository;

import com.onda.inventory.entity.Ticket;
import com.onda.inventory.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    Optional<Ticket> findByTicketNumber(String ticketNumber);
    
    List<Ticket> findByStatus(Ticket.Status status);
    
    List<Ticket> findByPriority(Ticket.Priority priority);
    
    List<Ticket> findByReportedBy(User reportedBy);
    
    List<Ticket> findByAssignedTo(User assignedTo);
    
    @Query("SELECT t FROM Ticket t WHERE t.status IN ('NEW', 'IN_PROGRESS')")
    List<Ticket> findOpenTickets();
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo = :user AND t.status IN ('NEW', 'IN_PROGRESS')")
    List<Ticket> findOpenTicketsByAssignedTo(@Param("user") User user);
    
    @Query("SELECT t FROM Ticket t WHERE " +
           "(LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
           "LOWER(t.ticketNumber) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Ticket> findBySearchTerm(@Param("search") String search, Pageable pageable);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.status = :status")
    long countByStatus(@Param("status") Ticket.Status status);
    
    @Query("SELECT COUNT(t) FROM Ticket t WHERE t.priority = :priority AND t.status IN ('NEW', 'IN_PROGRESS')")
    long countOpenTicketsByPriority(@Param("priority") Ticket.Priority priority);
    
    @Query("SELECT t FROM Ticket t WHERE t.createdAt BETWEEN :startDate AND :endDate")
    List<Ticket> findByCreatedAtBetween(@Param("startDate") LocalDateTime startDate, 
                                       @Param("endDate") LocalDateTime endDate);
    
    List<Ticket> findByPriorityAndStatusNot(Ticket.Priority priority, Ticket.Status status);
    
    @Query("SELECT t FROM Ticket t WHERE t.priority = 'HIGH' AND t.status IN ('NEW', 'IN_PROGRESS') AND t.createdAt < :cutoffDate")
    List<Ticket> findOldHighPriorityTickets(@Param("cutoffDate") LocalDateTime cutoffDate);
    
    @Query("SELECT t FROM Ticket t WHERE t.assignedTo = :user ORDER BY t.priority DESC, t.createdAt ASC")
    List<Ticket> findByAssignedToOrderByPriorityAndDate(@Param("user") User user);
}
