package com.vyloop.backend.repository;

import com.vyloop.backend.model.Goal;
import com.vyloop.backend.model.GoalStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface GoalRepository extends JpaRepository<Goal, Long> {

    Page<Goal> findAllByUserEmailOrderByCreatedAtDesc(
            String email, Pageable pageable);

    Optional<Goal> findByIdAndUserEmail(Long id, String email);
    long countByUserEmailAndStatus(String email, GoalStatus status);

long countByUserEmail(String email);
}