
package com.vyloop.backend.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "scratch_coupons")
public class ScratchCoupon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String rewardDescription;

    @Column(nullable = false)
    private int rewardPoints = 0;

    @Column(nullable = false, unique = true, length = 32)
    private String codePrefix;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "product_name", length = 150)
    private String productName;

    @Column(name = "product_url", length = 1000)
    private String productUrl;

    @Column(name = "product_image_url", length = 1000)
    private String productImageUrl;

    @Column(name = "milestone_points")
    private Integer milestonePoints;

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getRewardDescription() { return rewardDescription; }
    public int getRewardPoints() { return rewardPoints; }
    public String getCodePrefix() { return codePrefix; }
    public boolean isActive() { return active; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getProductName() { return productName; }
    public String getProductUrl() { return productUrl; }
    public String getProductImageUrl() { return productImageUrl; }
    public Integer getMilestonePoints() { return milestonePoints; }
}
