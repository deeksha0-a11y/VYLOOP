
package com.vyloop.backend.repository;

import com.vyloop.backend.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    @EntityGraph(attributePaths = "actor")
    Page<Notification> findAllByUserEmailOrderByCreatedAtDesc(
            String email, Pageable pageable);

    long countByUserEmailAndReadFalse(String email);
}
