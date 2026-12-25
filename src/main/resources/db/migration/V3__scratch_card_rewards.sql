CREATE TABLE scratch_coupons (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    reward_description VARCHAR(255) NOT NULL,
    reward_points INT NOT NULL,
    code_prefix VARCHAR(32) NOT NULL,
    active BIT NOT NULL,
    created_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scratch_coupon_prefix (code_prefix)
);

CREATE TABLE scratch_card_claims (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    coupon_id BIGINT NOT NULL,
    coupon_code VARCHAR(64) NOT NULL,
    reward_points INT NOT NULL,
    reward_granted BIT NOT NULL,
    scratched_at DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_scratch_user_coupon (user_id, coupon_id),
    UNIQUE KEY uk_scratch_coupon_code (coupon_code),
    CONSTRAINT fk_scratch_claim_user
        FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_scratch_claim_coupon
        FOREIGN KEY (coupon_id) REFERENCES scratch_coupons (id)
);

INSERT IGNORE INTO scratch_coupons
    (title, reward_description, reward_points, code_prefix, active, created_at)
VALUES
    ('Bonus Points', '10 bonus VYLOOP points added to your balance.', 10,
        'VYLOOP-10', b'1', CURRENT_TIMESTAMP(6)),
    ('Bonus Points', '25 bonus VYLOOP points added to your balance.', 25,
        'VYLOOP-25', b'1', CURRENT_TIMESTAMP(6)),
    ('Bonus Points', '50 bonus VYLOOP points added to your balance.', 50,
        'VYLOOP-50', b'1', CURRENT_TIMESTAMP(6));
