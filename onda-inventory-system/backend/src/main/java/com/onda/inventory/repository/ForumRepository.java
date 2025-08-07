package com.onda.inventory.repository;

import com.onda.inventory.model.Forum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumRepository extends JpaRepository<Forum, Long> {
    
    // Find forums created by a specific technician
    List<Forum> findByCreatedByTechnicienId(Long technicienId);
    
    // Find forums where the technician has participated (either created or replied)
    @Query("SELECT DISTINCT f FROM Forum f LEFT JOIN f.messages m " +
           "WHERE f.createdByTechnicien.id = :technicienId OR m.technicien.id = :technicienId")
    List<Forum> findForumsForTechnician(@Param("technicienId") Long technicienId);
}
