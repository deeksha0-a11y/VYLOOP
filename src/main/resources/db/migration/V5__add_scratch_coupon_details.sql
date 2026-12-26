
ALTER TABLE scratch_coupons
    ADD COLUMN merchant_name VARCHAR(100) NULL,
    ADD COLUMN discount_type VARCHAR(20) NULL,
    ADD COLUMN discount_value INT NULL,
    ADD COLUMN merchant_url VARCHAR(500) NULL,
    ADD COLUMN coupon_code VARCHAR(64) NULL,
    ADD COLUMN expiry_date DATETIME(6) NULL,
    ADD COLUMN terms_conditions VARCHAR(1000) NULL;

-- The same merchant coupon may be used by multiple users.
ALTER TABLE scratch_card_claims
    DROP INDEX uk_scratch_coupon_code;
