package com.vyloop.backend.repository;

import com.vyloop.backend.model.ScratchCardClaim;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ScratchCardClaimRepository
        extends JpaRepository<ScratchCardClaim, Long> {

    @Query("""
        SELECT claim FROM ScratchCardClaim claim
        JOIN FETCH claim.coupon
        WHERE claim.user.id = :userId
    """)
    List<ScratchCardClaim> findAllForUser(
            @Param("userId") Long userId);

    Optional<ScratchCardClaim> findByUser_IdAndCoupon_Id(
            Long userId, Long couponId);
}
