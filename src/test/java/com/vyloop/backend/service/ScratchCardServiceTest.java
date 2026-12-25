package com.vyloop.backend.service;

import com.vyloop.backend.dto.ScratchClaimResponse;
import com.vyloop.backend.model.ScratchCardClaim;
import com.vyloop.backend.model.ScratchCoupon;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.ScratchCardClaimRepository;
import com.vyloop.backend.repository.ScratchCouponRepository;
import com.vyloop.backend.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ScratchCardServiceTest {

    @Test
    void awardsPointsOnceAndReturnsExistingClaimOnRepeat() {
        UserRepository users = mock(UserRepository.class);
        ScratchCouponRepository coupons =
                mock(ScratchCouponRepository.class);
        ScratchCardClaimRepository claims =
                mock(ScratchCardClaimRepository.class);
        ScratchCardService service =
                new ScratchCardService(coupons, claims, users, 50);

        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(user.getPoints()).thenReturn(50);
        when(users.findByEmailForUpdate("user@example.test"))
                .thenReturn(Optional.of(user));

        ScratchCoupon coupon = mock(ScratchCoupon.class);
        when(coupon.getId()).thenReturn(12L);
        when(coupon.getRewardPoints()).thenReturn(25);
        when(coupon.getCodePrefix()).thenReturn("VYLOOP-25");
        when(coupon.getTitle()).thenReturn("Bonus Points");
        when(coupon.getRewardDescription())
                .thenReturn("25 bonus points added.");
        when(coupons.findByIdAndActiveTrue(12L))
                .thenReturn(Optional.of(coupon));
        ScratchCardClaim previousClaim = savedClaim(coupon);
        AtomicInteger claimLookups = new AtomicInteger();
        when(claims.findByUser_IdAndCoupon_Id(7L, 12L))
                .thenAnswer(invocation ->
                        claimLookups.getAndIncrement() == 0
                                ? Optional.empty()
                                : Optional.of(previousClaim));
        when(users.addPoints(7L, 25)).thenReturn(1);
        when(claims.saveAndFlush(any(ScratchCardClaim.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0, ScratchCardClaim.class));

        ScratchClaimResponse first =
                service.scratch("user@example.test", 12L);
        ScratchClaimResponse repeated =
                service.scratch("user@example.test", 12L);

        assertEquals(75, first.currentPoints());
        assertFalse(first.alreadyScratched());
        assertEquals(25, first.card().rewardPoints());
        assertTrue(first.card().couponCode().startsWith("VYLOOP-25-"));
        assertTrue(repeated.alreadyScratched());
        verify(users).addPoints(7L, 25);
        verify(claims).saveAndFlush(any(ScratchCardClaim.class));
    }

    @Test
    void doesNotClaimOrAwardWhenBalanceIsBelowUnlockThreshold() {
        UserRepository users = mock(UserRepository.class);
        ScratchCouponRepository coupons =
                mock(ScratchCouponRepository.class);
        ScratchCardClaimRepository claims =
                mock(ScratchCardClaimRepository.class);
        ScratchCardService service =
                new ScratchCardService(coupons, claims, users, 50);

        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(user.getPoints()).thenReturn(49);
        when(users.findByEmailForUpdate("user@example.test"))
                .thenReturn(Optional.of(user));

        ScratchCoupon coupon = mock(ScratchCoupon.class);
        when(coupon.getId()).thenReturn(12L);
        when(coupon.getRewardPoints()).thenReturn(25);
        when(coupons.findByIdAndActiveTrue(12L))
                .thenReturn(Optional.of(coupon));
        when(claims.findByUser_IdAndCoupon_Id(7L, 12L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.scratch("user@example.test", 12L));
        verify(users, never()).addPoints(anyLong(), anyInt());
        verify(claims, never()).saveAndFlush(any(ScratchCardClaim.class));
    }

    private ScratchCardClaim savedClaim(ScratchCoupon coupon) {
        ScratchCardClaim claim = mock(ScratchCardClaim.class);
        when(claim.getCoupon()).thenReturn(coupon);
        when(claim.getRewardPoints()).thenReturn(25);
        when(claim.getCouponCode()).thenReturn("VYLOOP-25-UNIQUE");
        when(claim.isRewardGranted()).thenReturn(true);
        return claim;
    }
}
