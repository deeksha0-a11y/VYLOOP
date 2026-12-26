
UPDATE scratch_coupons
SET title = 'Fashion Discount',
    reward_description = 'Get 10% off eligible fashion products.',
    reward_points = 0
WHERE code_prefix = 'VYLOOP-10';

UPDATE scratch_coupons
SET title = 'Electronics Discount',
    reward_description = 'Get 15% off eligible electronics products.',
    reward_points = 0
WHERE code_prefix = 'VYLOOP-25';

UPDATE scratch_coupons
SET title = 'Beauty Discount',
    reward_description = 'Get 20% off eligible beauty products.',
    reward_points = 0
WHERE code_prefix = 'VYLOOP-50';

INSERT INTO scratch_coupons
    (title, reward_description, reward_points, code_prefix, active, created_at)
VALUES
    ('Lifestyle Discount',
     'Get 10% off eligible lifestyle products.',
     0, 'LIFESTYLE10', b'1', CURRENT_TIMESTAMP(6)),
    ('Accessories Discount',
     'Get 15% off eligible accessories products.',
     0, 'ACCESSORIES15', b'1', CURRENT_TIMESTAMP(6));
