package com.vyloop.backend.repository;

import com.vyloop.backend.model.ScratchCoupon;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScratchCouponRepository
        extends JpaRepository<ScratchCoupon, Long> {

    List<ScratchCoupon> findAllByActiveTrueOrderByIdAsc();

    Optional<ScratchCoupon> findByIdAndActiveTrue(Long id);
}
