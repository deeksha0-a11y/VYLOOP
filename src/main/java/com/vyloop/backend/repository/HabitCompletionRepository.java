package com.vyloop.backend.repository;

import com.vyloop.backend.model.HabitCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface HabitCompletionRepository
        extends JpaRepository<HabitCompletion, Long> {

    boolean existsByHabitIdAndCompletedDate(
            Long habitId, LocalDate completedDate);

    List<HabitCompletion> findAllByHabitIdOrderByCompletedDateDesc(
            Long habitId);

    Optional<HabitCompletion> findByHabitIdAndCompletedDate(
            Long habitId, LocalDate completedDate);

            void deleteAllByHabitId(Long habitId);
            long countByHabitUserEmail(String email);
}