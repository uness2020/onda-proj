package com.onda.inventory.repository;

import com.onda.inventory.model.ForumMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ForumMessageRepository extends JpaRepository<ForumMessage, Long> {
    List<ForumMessage> findByForumIdOrderByCreatedAtAsc(Long forumId);
}
