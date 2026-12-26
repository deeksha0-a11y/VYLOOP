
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

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ScratchCardServiceTest {

    @Test
    void scratchesUnlockedProductWithoutAwardingPoints() {
        UserRepository users = mock(UserRepository.class);
        ScratchCouponRepository coupons = mock(ScratchCouponRepository.class);
        ScratchCardClaimRepository claims = mock(ScratchCardClaimRepository.class);

        ScratchCardService service =
                new ScratchCardService(coupons, claims, users);

        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(user.getPoints()).thenReturn(50);
        when(users.findByEmailForUpdate("user@example.test"))
                .thenReturn(Optional.of(user));

        ScratchCoupon coupon = mock(ScratchCoupon.class);
        when(coupon.getId()).thenReturn(12L);
        when(coupon.getMilestonePoints()).thenReturn(50);
        when(coupon.getTitle()).thenReturn("Study Lamp");
        when(coupon.getRewardDescription())
                .thenReturn("A study lamp product listing.");
        when(coupon.getProductName())
                .thenReturn("Orient Electric Twinkle Desk Lamp");
        when(coupon.getProductUrl())
                .thenReturn("https://orientelectric.com/products/twinkle-desk-lamp-for-study-3-color-option");
        when(coupons.findByIdAndActiveTrue(12L))
                .thenReturn(Optional.of(coupon));

        when(claims.findByUser_IdAndCoupon_Id(7L, 12L))
                .thenReturn(Optional.empty());

        when(claims.saveAndFlush(any(ScratchCardClaim.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        ScratchClaimResponse result =
                service.scratch("user@example.test", 12L);

        assertFalse(result.alreadyScratched());
        assertEquals(50, result.currentPoints());
        assertEquals(0, result.card().rewardPoints());
        assertEquals("Orient Electric Twinkle Desk Lamp",
                result.card().productName());
        assertEquals(
                "https://orientelectric.com/products/twinkle-desk-lamp-for-study-3-color-option",
                result.card().productUrl());

        verify(claims).saveAndFlush(any(ScratchCardClaim.class));
        verify(users, never()).addPoints(anyLong(), anyInt());
    }

    @Test
    void returnsExistingClaimWhenProductWasAlreadyScratched() {
        UserRepository users = mock(UserRepository.class);
        ScratchCouponRepository coupons = mock(ScratchCouponRepository.class);
        ScratchCardClaimRepository claims = mock(ScratchCardClaimRepository.class);

        ScratchCardService service =
                new ScratchCardService(coupons, claims, users);

        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(user.getPoints()).thenReturn(50);
        when(users.findByEmailForUpdate("user@example.test"))
                .thenReturn(Optional.of(user));

        ScratchCoupon coupon = mock(ScratchCoupon.class);
        when(coupon.getId()).thenReturn(12L);
        when(coupon.getMilestonePoints()).thenReturn(50);
        when(coupon.getTitle()).thenReturn("Study Lamp");
        when(coupon.getRewardDescription()).thenReturn("Study lamp listing.");
        when(coupon.getProductName()).thenReturn("Study Lamp");
        when(coupon.getProductUrl()).thenReturn("https://example.com/product");
        when(coupons.findByIdAndActiveTrue(12L))
                .thenReturn(Optional.of(coupon));

        ScratchCardClaim previousClaim = mock(ScratchCardClaim.class);
        when(previousClaim.getCoupon()).thenReturn(coupon);

        when(claims.findByUser_IdAndCoupon_Id(7L, 12L))
                .thenReturn(Optional.of(previousClaim));

        ScratchClaimResponse result =
                service.scratch("user@example.test", 12L);

        assertTrue(result.alreadyScratched());
        assertTrue(result.card().scratched());
        assertEquals("Study Lamp", result.card().productName());

        verify(claims, never()).saveAndFlush(any(ScratchCardClaim.class));
        verify(users, never()).addPoints(anyLong(), anyInt());
    }

    @Test
    void rejectsProductWhenPointsAreBelowMilestone() {
        UserRepository users = mock(UserRepository.class);
        ScratchCouponRepository coupons = mock(ScratchCouponRepository.class);
        ScratchCardClaimRepository claims = mock(ScratchCardClaimRepository.class);

        ScratchCardService service =
                new ScratchCardService(coupons, claims, users);

        User user = mock(User.class);
        when(user.getId()).thenReturn(7L);
        when(user.getPoints()).thenReturn(49);
        when(users.findByEmailForUpdate("user@example.test"))
                .thenReturn(Optional.of(user));

        ScratchCoupon coupon = mock(ScratchCoupon.class);
        when(coupon.getId()).thenReturn(12L);
        when(coupon.getMilestonePoints()).thenReturn(50);
        when(coupons.findByIdAndActiveTrue(12L))
                .thenReturn(Optional.of(coupon));

        when(claims.findByUser_IdAndCoupon_Id(7L, 12L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResponseStatusException.class,
                () -> service.scratch("user@example.test", 12L));

        verify(claims, never()).saveAndFlush(any(ScratchCardClaim.class));
        verify(users, never()).addPoints(anyLong(), anyInt());
    }
}
