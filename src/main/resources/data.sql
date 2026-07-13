-- ============================================================
-- CATEGORIES
-- ============================================================
INSERT INTO categories (id, name, slug, parent_id) VALUES
(1, 'Kitchen', 'cuisine', NULL),
(2, 'Dining', 'salle-a-manger', NULL),
(3, 'Décor', 'decoration', NULL),
(4, 'Plates', 'assiettes', 2),
(5, 'Cutlery', 'couverts', 2),
(6, 'Kitchen Tables', 'tables-de-cuisine', 1),
(7, 'Decorative Objects', 'objets-decoratifs', 3),
(8, 'Glasses', 'verres', 2);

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
(1, 'Porcelain Plates Set', 'assiettes-porcelaine',
 'Elegant set of 6 white porcelain plates. Perfect for everyday meals and special occasions. Microwave and dishwasher safe.',
 'Porcelain Plates Set | MaisonHome',
 'Shop our premium porcelain plates set. Elegant and durable. Fast delivery in Lebanon.',
 450000, 4, true, CURRENT_TIMESTAMP),

(2, 'Wooden Kitchen Table', 'table-cuisine-bois',
 'Solid oak wood kitchen table. Seats up to 6 people. Modern rustic design that fits any home.',
 'Wooden Kitchen Table | MaisonHome',
 'Solid oak wooden kitchen table. Seats 6. Comfort and style for your kitchen. Shop now.',
 6500000, 6, true, CURRENT_TIMESTAMP),

(3, 'Stainless Steel Cutlery Set', 'couverts-acier-inoxydable',
 '24-piece cutlery set made of high-quality stainless steel. Includes forks, knives, spoons, and teaspoons. Rust-resistant and dishwasher safe.',
 'Stainless Steel Cutlery Set | MaisonHome',
 '24-piece stainless steel cutlery set. Durable and elegant. Order online.',
 750000, 5, true, CURRENT_TIMESTAMP),

(4, 'Ceramic Decorative Vase', 'vase-decoratif-ceramique',
 'Handcrafted ceramic vase with a minimalist design. Perfect for fresh or dried flowers to enhance your living room décor.',
 'Ceramic Decorative Vase | MaisonHome',
 'Handcrafted ceramic decorative vase. Minimalist design for home decor. Fast delivery Lebanon.',
 1000000, 7, true, CURRENT_TIMESTAMP),

(5, 'Elegant Wall Mirror', 'miroir-mural-elegant',
 'Large round wall mirror with a thin gold-finished metal frame. Adds light and a sense of space to any room.',
 'Elegant Wall Mirror | MaisonHome',
 'Large round wall mirror with gold frame. Enhance your interior space. Shop MaisonHome.',
 1550000, 7, true, CURRENT_TIMESTAMP),

(6, 'Deep Soup Plates', 'assiettes-creuses',
 'Set of 4 deep ceramic plates, perfect for soups, pasta, and salads. Beautiful earthy tones.',
 'Deep Soup Plates Set | MaisonHome',
 'Set of 4 ceramic deep soup plates in earthy tones. Free delivery over 1,500,000 LBP.',
 350000, 4, true, CURRENT_TIMESTAMP),

(7, 'Modern Kitchen Chairs', 'chaises-de-cuisine',
 'Set of 2 modern kitchen chairs with comfortable cushioned seats and sturdy wooden legs.',
 'Modern Kitchen Chairs | MaisonHome',
 'Set of 2 modern kitchen chairs. Comfortable and durable. Upgrade your kitchen.',
 1850000, 1, true, CURRENT_TIMESTAMP),

(8, 'Crystal Wine Glasses', 'verres-a-vin-cristal',
 'Set of 6 premium crystal wine glasses. Elegant stemware designed to enhance the aroma and flavor of your favorite wines.',
 'Crystal Wine Glasses | MaisonHome',
 'Set of 6 crystal wine glasses. Elegant stemware for your dining table. Order at MaisonHome.',
 1650000, 8, true, CURRENT_TIMESTAMP);

-- ============================================================
-- PRODUCT IMAGES
-- ============================================================
INSERT INTO product_images (id, product_id, image_url, alt_text, is_main, sort_order) VALUES
(1, 1, 'https://images.unsplash.com/photo-1616645512228-5690b6ce7a9d?w=600&h=720&fit=crop', 'Porcelain Plates', true, 1),
(2, 2, 'https://images.unsplash.com/photo-1577140917170-285929fb55b7?w=600&h=720&fit=crop', 'Wooden Kitchen Table', true, 1),
(3, 3, 'https://images.unsplash.com/photo-1582283584824-32213e4b7bce?w=600&h=720&fit=crop', 'Stainless Steel Cutlery', true, 1),
(4, 4, 'https://images.unsplash.com/photo-1581783342308-f792dbdd27c5?w=600&h=720&fit=crop', 'Ceramic Vase', true, 1),
(5, 5, 'https://images.unsplash.com/photo-1618220179428-22790b46a0eb?w=600&h=720&fit=crop', 'Wall Mirror', true, 1),
(6, 6, 'https://images.unsplash.com/photo-1606760227091-3dd870d97f1d?w=600&h=720&fit=crop', 'Deep Soup Plates', true, 1),
(7, 7, 'https://images.unsplash.com/photo-1503602642458-232111445657?w=600&h=720&fit=crop', 'Kitchen Chairs', true, 1),
(8, 8, 'https://images.unsplash.com/photo-1585553616435-2dc0a54e271d?w=600&h=720&fit=crop', 'Crystal Wine Glasses', true, 1);

-- ============================================================
-- PRODUCT VARIANTS
-- ============================================================
INSERT INTO product_variants (id, product_id, size, color, color_hex, stock_quantity, price_override, sku) VALUES
-- Porcelain Plates Set
(1, 1, 'Standard', 'White', '#ffffff', 15, NULL, 'PLT-PRC-WHT'),
(2, 1, 'Standard', 'Off-White', '#f8f8f8', 25, NULL, 'PLT-PRC-OFF'),
-- Wooden Kitchen Table
(3, 2, '160x90cm', 'Natural Oak', '#8b5a2b', 5, NULL, 'TBL-OAK-160'),
(4, 2, '180x90cm', 'Natural Oak', '#8b5a2b', 3, 7500000, 'TBL-OAK-180'),
-- Stainless Steel Cutlery Set
(5, 3, '24 pcs', 'Silver', '#c0c0c0', 20, NULL, 'CUT-STL-24'),
(6, 3, '24 pcs', 'Matte Black', '#2b2b2b', 10, 850000, 'CUT-BLK-24'),
-- Ceramic Decorative Vase
(7, 4, 'Medium', 'Beige', '#d1c7b7', 12, NULL, 'VAS-CER-BEI-M'),
(8, 4, 'Large', 'Beige', '#d1c7b7', 8, 1200000, 'VAS-CER-BEI-L'),
-- Elegant Wall Mirror
(9, 5, '60cm', 'Gold', '#d4af37', 10, NULL, 'MIR-GLD-60'),
(10, 5, '80cm', 'Gold', '#d4af37', 5, 2100000, 'MIR-GLD-80'),
-- Deep Soup Plates
(11, 6, 'Standard', 'Terracotta', '#e2725b', 15, NULL, 'SPL-TER-STD'),
(12, 6, 'Standard', 'Sage Green', '#9dc183', 20, NULL, 'SPL-SAG-STD'),
-- Modern Kitchen Chairs
(13, 7, 'Standard', 'Light Grey', '#d3d3d3', 12, NULL, 'CHR-GRY-STD'),
(14, 7, 'Standard', 'Charcoal', '#36454f', 18, NULL, 'CHR-CHA-STD'),
-- Crystal Wine Glasses
(15, 8, '350ml', 'Clear', '#ffffff', 25, NULL, 'GLS-WIN-350'),
(16, 8, '450ml', 'Clear', '#ffffff', 15, 1850000, 'GLS-WIN-450');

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
