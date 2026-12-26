
-- Add the individual product listing URLs to the five scratch cards.
-- V3, V4 and V5 remain unchanged.

UPDATE scratch_coupons
SET product_name = 'Orient Electric Twinkle Desk Lamp',
    product_url = 'https://orientelectric.com/products/twinkle-desk-lamp-for-study-3-color-option'
WHERE code_prefix = 'VYLOOP-10';

UPDATE scratch_coupons
SET product_name = 'Gear Aspire Laptop Backpack',
    product_url = 'https://www.bigbasket.com/pd/40369127/gear-aspire-lbp-black-30-l/?nc=l3category'
WHERE code_prefix = 'VYLOOP-25';

UPDATE scratch_coupons
SET product_name = 'GO24 Stainless Steel Water Bottle',
    product_url = 'https://www.zepto.com/pn/go24-stainless-steel-water-bottle-fast-fridge-cooling-leakproof/pvid/fe3883dc-f2a9-480a-9117-5df75514bd76'
WHERE code_prefix = 'VYLOOP-50';

UPDATE scratch_coupons
SET product_name = 'Papboo Grow A5 Ruled Notebook',
    product_url = 'https://www.bigbasket.com/pd/40350765/papboo-ruled-120-pages-soft-bound-notebook-grow-80-gsm-1-pc/'
WHERE code_prefix = 'LIFESTYLE10';

UPDATE scratch_coupons
SET product_name = 'Portronics Toad 7 Wireless Mouse',
    product_url = 'https://www.portronics.com/products/toad-7'
WHERE code_prefix = 'ACCESSORIES15';
