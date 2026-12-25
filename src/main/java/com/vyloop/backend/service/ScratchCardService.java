package com.vyloop.backend.service;

import com.vyloop.backend.dto.ScratchCardResponse;
import com.vyloop.backend.dto.ScratchCardsResponse;
import com.vyloop.backend.dto.ScratchClaimResponse;
import com.vyloop.backend.model.ScratchCardClaim;
import com.vyloop.backend.model.ScratchCoupon;
import com.vyloop.backend.model.User;
import com.vyloop.backend.repository.ScratchCardClaimRepository;
import com.vyloop.backend.repository.ScratchCouponRepository;
import com.vyloop.backend.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ScratchCardService {

    private final ScratchCouponRepository couponRepository;
    private final ScratchCardClaimRepository claimRepository;
    private final UserRepository userRepository;
    private final int pointsRequired;

    public ScratchCardService(
            ScratchCouponRepository couponRepository,
            ScratchCardClaimRepository claimRepository,
            UserRepository userRepository,
            @Value("${vyloop.scratch-card.unlock-points:50}")
                    int pointsRequired) {
        this.couponRepository = couponRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
        this.pointsRequired = pointsRequired;
    }

    @Transactional(readOnly = true)
    public ScratchCardsResponse getCards(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        int currentPoints = pointsOf(user);
        Map<Long, ScratchCardClaim> claims = new HashMap<>();
        claimRepository.findAllForUser(user.getId())
                .forEach(claim -> claims.put(
                        claim.getCoupon().getId(), claim));

        List<ScratchCardResponse> cards =
                couponRepository.findAllByActiveTrueOrderByIdAsc()
                        .stream()
                        .map(coupon -> toResponse(
                                coupon,
                                claims.get(coupon.getId()),
                                currentPoints >= pointsRequired))
                        .toList();

        return new ScratchCardsResponse(
                currentPoints, pointsRequired, cards);
    }

    @Transactional
    public ScratchClaimResponse scratch(String email, Long couponId) {
        User user = userRepository.findByEmailForUpdate(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));
        ScratchCoupon coupon = couponRepository
                .findByIdAndActiveTrue(couponId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Scratch card not found"));

        Optional<ScratchCardClaim> previousClaim =
                claimRepository.findByUser_IdAndCoupon_Id(
                        user.getId(), coupon.getId());

        if (previousClaim.isPresent()) {
            return new ScratchClaimResponse(
                    toResponse(coupon, previousClaim.get(), true),
                    pointsOf(user),
                    true);
        }

        int currentPoints = pointsOf(user);
        if (currentPoints < pointsRequired) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You need " + pointsRequired
                            + " points to unlock scratch cards");
        }

        ScratchCardClaim claim = new ScratchCardClaim();
        claim.setUser(user);
        claim.setCoupon(coupon);
        claim.setRewardPoints(coupon.getRewardPoints());
        claim.setCouponCode(createCouponCode(coupon.getCodePrefix()));

        int updatedRows = userRepository.addPoints(
                user.getId(), coupon.getRewardPoints());
        if (updatedRows != 1) {
            throw new IllegalStateException(
                    "Unable to apply scratch card reward");
        }
        claim.setRewardGranted(true);
        claim = claimRepository.saveAndFlush(claim);

        return new ScratchClaimResponse(
                toResponse(coupon, claim, true),
                currentPoints + coupon.getRewardPoints(),
                false);
    }

    private ScratchCardResponse toResponse(
            ScratchCoupon coupon,
            ScratchCardClaim claim,
            boolean unlocked) {
        if (claim == null) {
            return new ScratchCardResponse(
                    coupon.getId(),
                    "Mystery reward",
                    unlocked,
                    false,
                    false,
                    null,
                    null,
                    null,
                    null);
        }

        return new ScratchCardResponse(
                coupon.getId(),
                coupon.getTitle(),
                unlocked,
                true,
                claim.isRewardGranted(),
                coupon.getRewardDescription(),
                claim.getRewardPoints(),
                claim.getCouponCode(),
                claim.getScratchedAt());
    }

    private int pointsOf(User user) {
        return user.getPoints() == null ? 0 : user.getPoints();
    }

    private String createCouponCode(String prefix) {
        String suffix = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase(Locale.ROOT);
        return prefix + "-" + suffix;
    }
}
