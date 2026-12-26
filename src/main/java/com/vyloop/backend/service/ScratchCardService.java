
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

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class ScratchCardService {

    private final ScratchCouponRepository couponRepository;
    private final ScratchCardClaimRepository claimRepository;
    private final UserRepository userRepository;

    public ScratchCardService(
            ScratchCouponRepository couponRepository,
            ScratchCardClaimRepository claimRepository,
            UserRepository userRepository) {
        this.couponRepository = couponRepository;
        this.claimRepository = claimRepository;
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public ScratchCardsResponse getCards(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User not found"));

        int currentPoints = pointsOf(user);

        List<ScratchCoupon> coupons =
                couponRepository.findAllByActiveTrueOrderByIdAsc();

        Map<Long, ScratchCardClaim> claims = new HashMap<>();

        claimRepository.findAllForUser(user.getId())
                .forEach(claim ->
                        claims.put(claim.getCoupon().getId(), claim));

        List<ScratchCardResponse> cards = coupons.stream()
                .map(coupon -> {
                    ScratchCardClaim claim = claims.get(coupon.getId());

                    int milestone = milestoneOf(coupon);

                    boolean unlocked =
                            currentPoints >= milestone || claim != null;

                    return toResponse(coupon, claim, unlocked);
                })
                .toList();

        int nextMilestone = coupons.stream()
                .mapToInt(this::milestoneOf)
                .filter(milestone -> milestone > currentPoints)
                .min()
                .orElse(0);

        return new ScratchCardsResponse(
                currentPoints,
                nextMilestone,
                cards
        );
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

        int currentPoints = pointsOf(user);

        if (previousClaim.isPresent()) {
            return new ScratchClaimResponse(
                    toResponse(coupon, previousClaim.get(), true),
                    currentPoints,
                    true
            );
        }

        int requiredPoints = milestoneOf(coupon);

        if (currentPoints < requiredPoints) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You need " + requiredPoints
                            + " points to unlock this product card."
            );
        }

        ScratchCardClaim claim = new ScratchCardClaim();
        claim.setUser(user);
        claim.setCoupon(coupon);

        // Product cards do not award points or generate coupon codes.
        claim.setRewardPoints(0);
        claim.setCouponCode("");
        claim.setRewardGranted(true);

        claim = claimRepository.saveAndFlush(claim);

        return new ScratchClaimResponse(
                toResponse(coupon, claim, true),
                currentPoints,
                false
        );
    }

    private ScratchCardResponse toResponse(
            ScratchCoupon coupon,
            ScratchCardClaim claim,
            boolean unlocked) {

        boolean scratched = claim != null;

        return new ScratchCardResponse(
                coupon.getId(),
                coupon.getTitle(),
                unlocked,
                scratched,
                scratched,
                coupon.getRewardDescription(),
                0,
                null,
                scratched ? claim.getScratchedAt() : null,
                coupon.getProductName(),
                scratched ? coupon.getProductUrl() : null,
                coupon.getProductImageUrl(),
                milestoneOf(coupon)
        );
    }

    private int milestoneOf(ScratchCoupon coupon) {

        if (coupon.getMilestonePoints() == null
                || coupon.getMilestonePoints() <= 0) {
            throw new IllegalStateException(
                    "Missing milestone points for scratch card ID "
                            + coupon.getId());
        }

        return coupon.getMilestonePoints();
    }

    private int pointsOf(User user) {
        return user.getPoints() == null ? 0 : user.getPoints();
    }
}
