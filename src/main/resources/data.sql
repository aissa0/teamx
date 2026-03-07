-- ============================================================
-- CATEGORIES
-- ============================================================
INSERT INTO categories (id, name, slug, parent_id) VALUES
(1, 'Men', 'hommes', NULL),
(2, 'Women', 'femmes', NULL),
(3, 'Kids', 'enfants', NULL),
(4, 'Shirts', 'chemises', 1),
(5, 'Pants', 'pantalons', 1),
(6, 'Dresses', 'robes', 2),
(7, 'Jackets & Coats', 'vestes', 2),
(8, 'T-Shirts', 't-shirts', 1);

-- ============================================================
-- USERS (password: "password" BCrypt)
-- ============================================================
INSERT INTO users (id, email, password_hash, first_name, last_name, role, created_at, active) VALUES
(1, 'admin@thestart.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin', 'TheStart', 'ADMIN', CURRENT_TIMESTAMP, true),
(2, 'client@thestart.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Ali', 'Hassan', 'CLIENT', CURRENT_TIMESTAMP, true);

-- ============================================================
-- PRODUCTS (prices in LBP)
-- ============================================================
INSERT INTO products (id, name, slug, description, meta_title, meta_description, base_price, category_id, active, created_at) VALUES
(1, 'Blue Oxford Shirt', 'chemise-oxford-bleue',
 'Classic Oxford shirt in 100% high-quality cotton. Straight cut, button-down collar, perfect for the office or casual outings. Machine washable.',
 'Blue Oxford Shirt for Men | TheStart Lebanon',
 'Shop our premium blue Oxford cotton shirt. Elegant straight cut for men. Fast delivery in Lebanon.',
 450000, 4, true, CURRENT_TIMESTAMP),

(2, 'Beige Chino Pants', 'pantalon-chino-beige',
 'Classic chino pants in stretch cotton. Modern slim cut, mid-rise waist. A must-have in every man wardrobe.',
 'Beige Chino Pants for Men | TheStart Lebanon',
 'Beige slim chino pants in stretch cotton. Comfort and style every day. Shop now.',
 650000, 5, true, CURRENT_TIMESTAMP),

(3, 'Floral Summer Dress', 'robe-fleurie-ete',
 'Light and colorful dress perfect for summer. Delicate floral print on white background, V-neck, mid-calf length. Made from recycled polyester.',
 'Floral Summer Dress for Women | TheStart Lebanon',
 'Beautiful floral summer dress. V-neck, light fabric, responsible fashion. Order online.',
 750000, 6, true, CURRENT_TIMESTAMP),

(4, 'Classic Denim Jacket', 'veste-en-jean-classic',
 '100% washed cotton denim jacket. Timeless straight cut with chest pockets and gold metallic buttons. A classic revisited.',
 'Classic Denim Jacket for Women | TheStart Lebanon',
 'Washed cotton denim jacket, straight classic cut for women. Fast delivery Lebanon.',
 1000000, 7, true, CURRENT_TIMESTAMP),

(5, 'Navy Striped Shirt', 'chemise-rayee-marine',
 'Navy and white striped shirt in cotton poplin. Inspired by great nautical classics, slim fit, classic collar. Assertive style.',
 'Navy Striped Shirt | TheStart Lebanon',
 'Navy striped shirt in cotton poplin, slim fit. Classic nautical style. Shop TheStart.',
 550000, 4, true, CURRENT_TIMESTAMP),

(6, 'Black Evening Dress', 'robe-soiree-noire',
 'Elegant evening dress in polyester crepe. V-neckline, partial open back, knee length. The perfect outfit for all your evenings.',
 'Black Evening Dress | TheStart Lebanon',
 'Elegant black evening dress in crepe. V-neck, open back. Free delivery over 1,500,000 LBP.',
 1250000, 6, true, CURRENT_TIMESTAMP),

(7, 'Grey Slim Pants', 'pantalon-slim-gris',
 'Slim pants in anthracite grey wool blend. Fitted cut, high waist, two side pockets and two back welt pockets. Urban elegance.',
 'Grey Slim Pants for Men | TheStart Lebanon',
 'Grey slim pants in wool blend. Fitted cut, high waist, business casual style.',
 850000, 5, true, CURRENT_TIMESTAMP),

(8, 'Elegant Camel Blazer', 'blazer-elegant-camel',
 'Premium camel wool blazer. Double-breasted, notched lapels, satin inner lining. The epitome of elegance.',
 'Camel Blazer for Women | TheStart Lebanon',
 'Double-breasted camel wool blazer. Notched lapels, satin lining. Order at TheStart.',
 1650000, 7, true, CURRENT_TIMESTAMP);

-- ============================================================
-- PRODUCT IMAGES
-- ============================================================
INSERT INTO product_images (id, product_id, image_url, alt_text, is_main, sort_order) VALUES
(1, 1, 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&h=720&fit=crop', 'Blue Oxford Shirt Men', true, 1),
(2, 2, 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=600&h=720&fit=crop', 'Beige Chino Pants Men', true, 1),
(3, 3, 'https://images.unsplash.com/photo-1496747611176-843222e1e57c?w=600&h=720&fit=crop', 'Floral Summer Dress Women', true, 1),
(4, 4, 'https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=600&h=720&fit=crop', 'Classic Denim Jacket Women', true, 1),
(5, 5, 'https://images.unsplash.com/photo-1620012253295-c15cc3e65df4?w=600&h=720&fit=crop', 'Navy Striped Shirt Men', true, 1),
(6, 6, 'https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=600&h=720&fit=crop', 'Black Evening Dress Women', true, 1),
(7, 7, 'https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?w=600&h=720&fit=crop', 'Grey Slim Pants Men', true, 1),
(8, 8, 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=600&h=720&fit=crop', 'Elegant Camel Blazer Women', true, 1);

-- ============================================================
-- PRODUCT VARIANTS
-- ============================================================
INSERT INTO product_variants (id, product_id, size, color, color_hex, stock_quantity, price_override, sku) VALUES
-- Blue Oxford Shirt
(1, 1, 'S', 'Oxford Blue', '#4a7ab5', 15, NULL, 'CHM-OXF-BLU-S'),
(2, 1, 'M', 'Oxford Blue', '#4a7ab5', 25, NULL, 'CHM-OXF-BLU-M'),
(3, 1, 'L', 'Oxford Blue', '#4a7ab5', 20, NULL, 'CHM-OXF-BLU-L'),
(4, 1, 'XL', 'Oxford Blue', '#4a7ab5', 10, NULL, 'CHM-OXF-BLU-XL'),
-- Beige Chino Pants
(5, 2, '38', 'Beige', '#c8a97e', 12, NULL, 'PNT-CHN-BEI-38'),
(6, 2, '40', 'Beige', '#c8a97e', 20, NULL, 'PNT-CHN-BEI-40'),
(7, 2, '42', 'Beige', '#c8a97e', 18, NULL, 'PNT-CHN-BEI-42'),
(8, 2, '44', 'Beige', '#c8a97e', 8, NULL, 'PNT-CHN-BEI-44'),
-- Floral Summer Dress
(9, 3, 'XS', 'Multicolor', '#e8b4a0', 10, NULL, 'ROB-FLR-MUL-XS'),
(10, 3, 'S', 'Multicolor', '#e8b4a0', 15, NULL, 'ROB-FLR-MUL-S'),
(11, 3, 'M', 'Multicolor', '#e8b4a0', 20, NULL, 'ROB-FLR-MUL-M'),
(12, 3, 'L', 'Multicolor', '#e8b4a0', 12, NULL, 'ROB-FLR-MUL-L'),
-- Classic Denim Jacket
(13, 4, 'S', 'Washed Blue', '#7b9cb8', 8, NULL, 'VES-JEN-BLD-S'),
(14, 4, 'M', 'Washed Blue', '#7b9cb8', 14, NULL, 'VES-JEN-BLD-M'),
(15, 4, 'L', 'Washed Blue', '#7b9cb8', 10, NULL, 'VES-JEN-BLD-L'),
-- Navy Striped Shirt
(16, 5, 'S', 'Navy/White', '#1a2f5e', 20, NULL, 'CHM-RAY-MAR-S'),
(17, 5, 'M', 'Navy/White', '#1a2f5e', 30, NULL, 'CHM-RAY-MAR-M'),
(18, 5, 'L', 'Navy/White', '#1a2f5e', 25, NULL, 'CHM-RAY-MAR-L'),
-- Black Evening Dress
(19, 6, 'XS', 'Black', '#1a1a1a', 5, NULL, 'ROB-SOI-NOI-XS'),
(20, 6, 'S', 'Black', '#1a1a1a', 10, NULL, 'ROB-SOI-NOI-S'),
(21, 6, 'M', 'Black', '#1a1a1a', 8, NULL, 'ROB-SOI-NOI-M'),
-- Grey Slim Pants
(22, 7, '38', 'Anthracite Grey', '#4a4a4a', 10, NULL, 'PNT-SLM-GRS-38'),
(23, 7, '40', 'Anthracite Grey', '#4a4a4a', 15, NULL, 'PNT-SLM-GRS-40'),
(24, 7, '42', 'Anthracite Grey', '#4a4a4a', 12, NULL, 'PNT-SLM-GRS-42'),
-- Camel Blazer
(25, 8, 'S', 'Camel', '#c4a06a', 6, NULL, 'BLZ-CAM-S'),
(26, 8, 'M', 'Camel', '#c4a06a', 10, NULL, 'BLZ-CAM-M'),
(27, 8, 'L', 'Camel', '#c4a06a', 8, NULL, 'BLZ-CAM-L');

-- ============================================================
-- RESET AUTO-INCREMENT SEQUENCES
-- Prevents primary key conflicts when new records are inserted
-- ============================================================
ALTER TABLE users ALTER COLUMN id RESTART WITH 100;
ALTER TABLE categories ALTER COLUMN id RESTART WITH 100;
ALTER TABLE products ALTER COLUMN id RESTART WITH 100;
ALTER TABLE product_images ALTER COLUMN id RESTART WITH 100;
ALTER TABLE product_variants ALTER COLUMN id RESTART WITH 100;
ALTER TABLE orders ALTER COLUMN id RESTART WITH 100;
ALTER TABLE order_items ALTER COLUMN id RESTART WITH 100;
ALTER TABLE cart_items ALTER COLUMN id RESTART WITH 100;

