package com.vyloop.backend.repository;

import com.vyloop.backend.model.DeliveryOutbox;

import jakarta.persistence.LockModeType;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

public interface DeliveryOutboxRepository
        extends JpaRepository<DeliveryOutbox, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT d FROM DeliveryOutbox d
        WHERE d.status = 'PENDING'
        AND d.availableAt <= :now
        ORDER BY d.createdAt
    """)
    List<DeliveryOutbox> findReadyForDelivery(
            @Param("now") LocalDateTime now,
            Pageable pageable);

    @Modifying
    @Transactional
    @Query("""
        DELETE FROM DeliveryOutbox d
        WHERE d.status IN ('SENT', 'FAILED')
        AND d.createdAt < :cutoff
    """)
    int deleteCompletedBefore(@Param("cutoff") LocalDateTime cutoff);
}
