package com.vyloop.backend.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "scratch_card_claims",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_scratch_user_coupon",
                        columnNames = {"user_id", "coupon_id"})
        })
public class ScratchCardClaim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "coupon_id", nullable = false)
    private ScratchCoupon coupon;

    @Column(nullable = false, unique = true, length = 64)
    private String couponCode;

    @Column(nullable = false)
    private int rewardPoints;

    @Column(nullable = false)
    private boolean rewardGranted;

    @Column(nullable = false)
    private LocalDateTime scratchedAt = LocalDateTime.now();

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public ScratchCoupon getCoupon() {
        return coupon;
    }

    public void setCoupon(ScratchCoupon coupon) {
        this.coupon = coupon;
    }

    public String getCouponCode() {
        return couponCode;
    }

    public void setCouponCode(String couponCode) {
        this.couponCode = couponCode;
    }

    public int getRewardPoints() {
        return rewardPoints;
    }

    public void setRewardPoints(int rewardPoints) {
        this.rewardPoints = rewardPoints;
    }

    public boolean isRewardGranted() {
        return rewardGranted;
    }

    public void setRewardGranted(boolean rewardGranted) {
        this.rewardGranted = rewardGranted;
    }

    public LocalDateTime getScratchedAt() {
        return scratchedAt;
    }
}
