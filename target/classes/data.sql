-- ============================================================
-- CATÉGORIES
-- ============================================================
INSERT INTO categories (id, name, slug, parent_id) VALUES
(1, 'Hommes', 'hommes', NULL),
(2, 'Femmes', 'femmes', NULL),
(3, 'Enfants', 'enfants', NULL),
(4, 'Chemises', 'chemises', 1),
(5, 'Pantalons', 'pantalons', 1),
(6, 'Robes', 'robes', 2),
(7, 'Vestes & Manteaux', 'vestes', 2),
(8, 'T-Shirts', 't-shirts', 1);

-- ============================================================
-- UTILISATEURS (mot de passe: "password" hashé BCrypt)
-- ============================================================
INSERT INTO users (id, email, password_hash, first_name, last_name, role, created_at, active) VALUES
(1, 'admin@boutique.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Admin', 'Boutique', 'ADMIN', CURRENT_TIMESTAMP, true),
(2, 'jean@dupont.com', '$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi', 'Jean', 'Dupont', 'CLIENT', CURRENT_TIMESTAMP, true);

-- ============================================================
-- PRODUITS
-- ============================================================
INSERT INTO products (id, name, slug, description, meta_title, meta_description, base_price, category_id, active, created_at) VALUES
(1, 'Chemise Oxford Bleue', 'chemise-oxford-bleue',
 'Chemise Oxford classique en coton 100% de haute qualité. Coupe droite, col boutonné, parfaite pour le bureau comme pour les sorties casual. Lavable en machine.',
 'Chemise Oxford Bleue Homme | Maison Vestia',
 'Achetez notre chemise Oxford bleue en coton premium. Coupe droite élégante pour homme.',
 59.99, 4, true, CURRENT_TIMESTAMP),

(2, 'Pantalon Chino Beige', 'pantalon-chino-beige',
 'Pantalon chino homme en coton stretch de qualité supérieure. Coupe slim moderne, taille mi-haute. Un essentiel du vestiaire masculin contemporain.',
 'Pantalon Chino Beige Homme | Maison Vestia',
 'Pantalon chino beige slim en coton stretch. Confort et style au quotidien.',
 79.99, 5, true, CURRENT_TIMESTAMP),

(3, 'Robe Fleurie Été', 'robe-fleurie-ete',
 'Robe légère et colorée en polyester recyclé. Imprimé floral délicat, col en V, longueur mi-mollet. Parfaite pour les journées ensoleillées.',
 'Robe Fleurie Été Femme | Maison Vestia',
 'Belle robe fleurie légère pour l''été. Imprimé floral, col en V, mode responsable.',
 89.99, 6, true, CURRENT_TIMESTAMP),

(4, 'Veste en Jean Classic', 'veste-en-jean-classic',
 'Veste en jean 100% coton délavé. Coupe droite intemporelle avec poches poitrine et boutons métalliques dorés. Un classique revisité.',
 'Veste en Jean Femme | Maison Vestia',
 'Veste en jean coton délavé, coupe droite classique pour femme. Livraison rapide.',
 119.99, 7, true, CURRENT_TIMESTAMP),

(5, 'Chemise Rayée Marine', 'chemise-rayee-marine',
 'Chemise rayée marine et blanc en popeline de coton. Inspirée des grands classiques nautiques, coupe ajustée, col classique. Style affirmé.',
 'Chemise Rayée Marine | Maison Vestia',
 'Chemise rayée marine en coton popeline, coupe ajustée. Style nautique classique.',
 64.99, 4, true, CURRENT_TIMESTAMP),

(6, 'Robe de Soirée Noire', 'robe-soiree-noire',
 'Robe de soirée élégante en crêpe de polyester. Décolleté en V, dos nu partiel, longueur genou. La tenue parfaite pour toutes vos soirées.',
 'Robe de Soirée Noire | Maison Vestia',
 'Robe de soirée noire élégante en crêpe. Décolleté V, dos nu. Livraison offerte.',
 149.99, 6, true, CURRENT_TIMESTAMP),

(7, 'Pantalon Slim Gris', 'pantalon-slim-gris',
 'Pantalon slim en laine mélangée gris anthracite. Coupe ajustée, taille haute, deux poches latérales et deux poches passepoilées au dos. Élégance urbaine.',
 'Pantalon Slim Gris Homme | Maison Vestia',
 'Pantalon slim gris en laine mélangée. Coupe ajustée, taille haute, style business casual.',
 99.99, 5, true, CURRENT_TIMESTAMP),

(8, 'Blazer Élégant Camel', 'blazer-elegant-camel',
 'Blazer en laine camel de qualité premium. Double boutonnage, revers crantés, doublure intérieure satinée. L''élégance par excellence.',
 'Blazer Camel Femme | Maison Vestia',
 'Blazer camel double boutonnage en laine premium. Revers crantés, doublure satinée.',
 199.99, 7, true, CURRENT_TIMESTAMP);

-- ============================================================
-- IMAGES DES PRODUITS
-- ============================================================
INSERT INTO product_images (id, product_id, image_url, alt_text, primary, sort_order) VALUES
(1, 1, 'https://images.unsplash.com/photo-1602810318383-e386cc2a3ccf?w=600&h=720&fit=crop', 'Chemise Oxford Bleue Homme', true, 1),
(2, 2, 'https://images.unsplash.com/photo-1473966968600-fa801b869a1a?w=600&h=720&fit=crop', 'Pantalon Chino Beige Homme', true, 1),
(3, 3, 'https://images.unsplash.com/photo-1496747611176-843222e1e57c?w=600&h=720&fit=crop', 'Robe Fleurie Été Femme', true, 1),
(4, 4, 'https://images.unsplash.com/photo-1576995853123-5a10305d93c0?w=600&h=720&fit=crop', 'Veste en Jean Femme', true, 1),
(5, 5, 'https://images.unsplash.com/photo-1620012253295-c15cc3e65df4?w=600&h=720&fit=crop', 'Chemise Rayée Marine Homme', true, 1),
(6, 6, 'https://images.unsplash.com/photo-1566174053879-31528523f8ae?w=600&h=720&fit=crop', 'Robe de Soirée Noire', true, 1),
(7, 7, 'https://images.unsplash.com/photo-1624378439575-d8705ad7ae80?w=600&h=720&fit=crop', 'Pantalon Slim Gris Homme', true, 1),
(8, 8, 'https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=600&h=720&fit=crop', 'Blazer Élégant Camel Femme', true, 1);

-- ============================================================
-- VARIANTES DE PRODUITS
-- ============================================================
INSERT INTO product_variants (id, product_id, size, color, color_hex, stock_quantity, price_override, sku) VALUES
-- Chemise Oxford Bleue
(1, 1, 'S', 'Bleu Oxford', '#4a7ab5', 15, NULL, 'CHM-OXF-BLU-S'),
(2, 1, 'M', 'Bleu Oxford', '#4a7ab5', 25, NULL, 'CHM-OXF-BLU-M'),
(3, 1, 'L', 'Bleu Oxford', '#4a7ab5', 20, NULL, 'CHM-OXF-BLU-L'),
(4, 1, 'XL', 'Bleu Oxford', '#4a7ab5', 10, NULL, 'CHM-OXF-BLU-XL'),
-- Pantalon Chino Beige
(5, 2, '38', 'Beige', '#c8a97e', 12, NULL, 'PNT-CHN-BEI-38'),
(6, 2, '40', 'Beige', '#c8a97e', 20, NULL, 'PNT-CHN-BEI-40'),
(7, 2, '42', 'Beige', '#c8a97e', 18, NULL, 'PNT-CHN-BEI-42'),
(8, 2, '44', 'Beige', '#c8a97e', 8, NULL,  'PNT-CHN-BEI-44'),
-- Robe Fleurie
(9, 3, 'XS', 'Multicolore', '#e8b4a0', 10, NULL, 'ROB-FLR-MUL-XS'),
(10, 3, 'S', 'Multicolore', '#e8b4a0', 15, NULL, 'ROB-FLR-MUL-S'),
(11, 3, 'M', 'Multicolore', '#e8b4a0', 20, NULL, 'ROB-FLR-MUL-M'),
(12, 3, 'L', 'Multicolore', '#e8b4a0', 12, NULL, 'ROB-FLR-MUL-L'),
-- Veste en Jean
(13, 4, 'S', 'Bleu Délavé', '#7b9cb8', 8, NULL, 'VES-JEN-BLD-S'),
(14, 4, 'M', 'Bleu Délavé', '#7b9cb8', 14, NULL, 'VES-JEN-BLD-M'),
(15, 4, 'L', 'Bleu Délavé', '#7b9cb8', 10, NULL, 'VES-JEN-BLD-L'),
-- Chemise Rayée Marine
(16, 5, 'S', 'Marine/Blanc', '#1a2f5e', 20, NULL, 'CHM-RAY-MAR-S'),
(17, 5, 'M', 'Marine/Blanc', '#1a2f5e', 30, NULL, 'CHM-RAY-MAR-M'),
(18, 5, 'L', 'Marine/Blanc', '#1a2f5e', 25, NULL, 'CHM-RAY-MAR-L'),
-- Robe de Soirée
(19, 6, 'XS', 'Noir', '#1a1a1a', 5, NULL, 'ROB-SOI-NOI-XS'),
(20, 6, 'S', 'Noir', '#1a1a1a', 10, NULL, 'ROB-SOI-NOI-S'),
(21, 6, 'M', 'Noir', '#1a1a1a', 8, NULL, 'ROB-SOI-NOI-M'),
-- Pantalon Slim Gris
(22, 7, '38', 'Gris Anthracite', '#4a4a4a', 10, NULL, 'PNT-SLM-GRS-38'),
(23, 7, '40', 'Gris Anthracite', '#4a4a4a', 15, NULL, 'PNT-SLM-GRS-40'),
(24, 7, '42', 'Gris Anthracite', '#4a4a4a', 12, NULL, 'PNT-SLM-GRS-42'),
-- Blazer Camel
(25, 8, 'S', 'Camel', '#c4a06a', 6, NULL, 'BLZ-CAM-S'),
(26, 8, 'M', 'Camel', '#c4a06a', 10, NULL, 'BLZ-CAM-M'),
(27, 8, 'L', 'Camel', '#c4a06a', 8, NULL, 'BLZ-CAM-L');
