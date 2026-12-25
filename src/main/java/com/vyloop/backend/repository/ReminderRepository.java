
package com.vyloop.backend.repository;

import com.vyloop.backend.model.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ReminderRepository
        extends JpaRepository<Reminder, Long> {

    Page<Reminder> findAllByUserEmailOrderByReminderTimeAsc(
            String email, Pageable pageable);

    Optional<Reminder> findByIdAndUserEmail(
            Long id, String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM Reminder r
        WHERE r.reminderTime <= :now
        AND r.triggered = false
        AND r.completed = false
    """)
    List<Reminder> findDueReminders(
            @Param("now") LocalDateTime now,
            Pageable pageable);
}
