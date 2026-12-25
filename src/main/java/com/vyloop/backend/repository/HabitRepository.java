package com.vyloop.backend.repository;

import com.vyloop.backend.model.Habit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HabitRepository extends JpaRepository<Habit, Long> {

    List<Habit> findAllByUserEmailOrderByCreatedAtDesc(String email);

    Optional<Habit> findByIdAndUserEmail(Long id, String email);
    long countByUserEmail(String email);
}