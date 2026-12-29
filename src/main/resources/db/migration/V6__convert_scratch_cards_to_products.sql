
-- Convert scratch-card rewards into product cards.

-- Add all product columns required by ScratchCoupon.java.
ALTER TABLE scratch_coupons
    ADD COLUMN product_name VARCHAR(150) NULL,
    ADD COLUMN product_url VARCHAR(1000) NULL,
    ADD COLUMN product_image_url VARCHAR(1000) NULL,
    ADD COLUMN milestone_points INT NULL;

-- Convert existing rewards into product cards.

UPDATE scratch_coupons
SET title = 'Study Lamp',
    product_name = 'Orient Electric Study Lamp',
    reward_description = 'A study lamp product listing.',
    milestone_points = 50,
    reward_points = 0
WHERE code_prefix = 'VYLOOP-10';

UPDATE scratch_coupons
SET title = 'Backpack',
    product_name = 'Gear Aspire Laptop Backpack',
    reward_description = 'A backpack product listing.',
    milestone_points = 150,
    reward_points = 0
WHERE code_prefix = 'VYLOOP-25';

UPDATE scratch_coupons
SET title = 'Water Bottle',
    product_name = 'GO24 Stainless Steel Bottle',
    reward_description = 'A water bottle product listing.',
    milestone_points = 300,
    reward_points = 0
WHERE code_prefix = 'VYLOOP-50';

UPDATE scratch_coupons
SET title = 'Notebook',
    product_name = 'Papboo Grow Notebook',
    reward_description = 'A notebook product listing.',
    milestone_points = 450,
    reward_points = 0
WHERE code_prefix = 'LIFESTYLE10';

UPDATE scratch_coupons
SET title = 'Wireless Mouse',
    product_name = 'Portronics Toad 7 Wireless Mouse',
    reward_description = 'A wireless mouse product listing.',
    milestone_points = 600,
    reward_points = 0
WHERE code_prefix = 'ACCESSORIES15';
