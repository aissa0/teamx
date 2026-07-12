package com.boutique.maison.config;

import com.boutique.maison.model.*;
import com.boutique.maison.repository.CategoryRepository;
import com.boutique.maison.repository.HeroSlideRepository;
import com.boutique.maison.repository.ProductRepository;
import com.boutique.maison.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Seeds home-goods data on startup.
 * Detects stale/old data (e.g. clothing categories) and replaces it.
 * Skips seeding when the correct categories already exist.
 * Uses JdbcTemplate for the clear operation to bypass FK ordering issues.
 */
@Component
public class DataInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final HeroSlideRepository heroSlideRepository;
    private final JdbcTemplate jdbc;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(CategoryRepository categoryRepository,
                           UserRepository userRepository,
                           ProductRepository productRepository,
                           HeroSlideRepository heroSlideRepository,
                           JdbcTemplate jdbc,
                           PasswordEncoder passwordEncoder) {
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.heroSlideRepository = heroSlideRepository;
        this.jdbc = jdbc;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        try {
            seed();
            seedHeroSlidesIfEmpty();
        } catch (Exception e) {
            log.error("DataInitializer failed — app will continue without seed data: {}", e.getMessage(), e);
        }
    }

    @Transactional
    protected void seed() {
        boolean hasCorrectData = categoryRepository.findBySlug("cuisine").isPresent();
        if (hasCorrectData) {
            log.info("DataInitializer: home-goods data already present, skipping.");
            return;
        }

        if (categoryRepository.count() > 0) {
            log.info("DataInitializer: old/stale categories detected — clearing and reseeding...");
            clearAll();
        }

        log.info("DataInitializer: seeding home-goods data...");
        seedCategories();
        seedUsers();
        seedProducts();
        seedHeroSlides();
        log.info("DataInitializer: seeding complete.");
    }

    /**
     * Deletes all rows using direct SQL in FK-safe order.
     * Disabling referential integrity allows deletion without worrying about order.
     */
    private void clearAll() {
        jdbc.execute("SET REFERENTIAL_INTEGRITY FALSE");
        try {
            jdbc.execute("DELETE FROM cart_items");
            jdbc.execute("DELETE FROM order_items");
            jdbc.execute("DELETE FROM orders");
            jdbc.execute("DELETE FROM product_images");
            jdbc.execute("DELETE FROM product_variants");
            jdbc.execute("DELETE FROM products");
            jdbc.execute("DELETE FROM categories");
            jdbc.execute("DELETE FROM users");
        } finally {
            jdbc.execute("SET REFERENTIAL_INTEGRITY TRUE");
        }
        log.info("DataInitializer: all old data cleared.");
    }

    /* ─── Categories ──────────────────────────────────────────── */

    private void seedCategories() {
        Category kitchen = cat("Kitchen",            "cuisine",           null);
        Category dining  = cat("Dining",             "salle-a-manger",    null);
        Category decor   = cat("Décor",              "decoration",        null);
                           cat("Plates",             "assiettes",         dining);
                           cat("Cutlery",            "couverts",          dining);
                           cat("Kitchen Tables",     "tables-de-cuisine", kitchen);
                           cat("Decorative Objects", "objets-decoratifs", decor);
                           cat("Glasses",            "verres",            dining);
    }

    private Category cat(String name, String slug, Category parent) {
        Category c = new Category();
        c.setName(name);
        c.setSlug(slug);
        c.setParent(parent);
        return categoryRepository.save(c);
    }

    /* ─── Users ───────────────────────────────────────────────── */

    private void seedUsers() {
        String hash = passwordEncoder.encode("password");
        saveUser("admin@thestart.com",  hash, "Admin", "TheStart", Role.ADMIN);
        saveUser("client@thestart.com", hash, "Ali",   "Hassan",   Role.CLIENT);
    }

    private void saveUser(String email, String hash, String first, String last, Role role) {
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(hash);
        u.setFirstName(first);
        u.setLastName(last);
        u.setRole(role);
        userRepository.save(u);
    }

    /* ─── Hero Slides (independent seeding) ────────────────────── */

    private void seedHeroSlidesIfEmpty() {
        if (heroSlideRepository.count() > 0) {
            return;
        }
        log.info("DataInitializer: seeding hero slides (independent run)...");
        seedHeroSlides();
    }

    /* ─── Hero Slides ──────────────────────────────────────────── */

    private void seedHeroSlides() {
        if (heroSlideRepository.count() > 0) {
            log.info("DataInitializer: hero slides already exist, skipping.");
            return;
        }

        heroSlide("The Art of Living Well",
            "Carefully curated home essentials for every room in your home.",
            "New Collection 2025",
            "https://images.unsplash.com/photo-1556909114-f6e7ad7d3136?w=1600&h=900&fit=crop",
            "Living room with elegant furniture",
            "Discover", "/catalogue",
            "Dining Collection", "/catalogue?categorie=2",
            0);

        heroSlide("Premium Kitchen & Dining",
            "Elevate your culinary experience with our handpicked selection.",
            "Quality You Deserve",
            "https://images.unsplash.com/photo-1556909172-54557c7e4fb7?w=1600&h=900&fit=crop",
            "Beautiful kitchen setting with dining table",
            "Shop Kitchen", "/catalogue?categorie=1",
            "View Dining", "/catalogue?categorie=2",
            1);

        heroSlide("Modern Décor for Every Home",
            "Transform your space with our curated decorative pieces.",
            "Interior Inspiration",
            "https://images.unsplash.com/photo-1586023492125-27b2c045efd7?w=1600&h=900&fit=crop",
            "Modern living room decor",
            "Explore Décor", "/catalogue?categorie=3",
            "Shop All", "/catalogue",
            2);

        log.info("DataInitializer: seeded {} hero slides.", 3);
    }

    private void heroSlide(String title, String subtitle, String eyebrow,
                           String imageUrl, String altText,
                           String btn1Text, String btn1Link,
                           String btn2Text, String btn2Link,
                           int sortOrder) {
        HeroSlide slide = new HeroSlide();
        slide.setTitle(title);
        slide.setSubtitle(subtitle);
        slide.setEyebrow(eyebrow);
        slide.setImageUrl(imageUrl);
        slide.setAltText(altText);
        slide.setButton1Text(btn1Text);
        slide.setButton1Link(btn1Link);
        slide.setButton2Text(btn2Text);
        slide.setButton2Link(btn2Link);
        slide.setSortOrder(sortOrder);
        slide.setActive(true);
        heroSlideRepository.save(slide);
    }

    /* ─── Products ────────────────────────────────────────────── */

    private void seedProducts() {
        Category plates  = categoryRepository.findBySlug("assiettes").orElseThrow();
        Category cutlery = categoryRepository.findBySlug("couverts").orElseThrow();
        Category tables  = categoryRepository.findBySlug("tables-de-cuisine").orElseThrow();
        Category deco    = categoryRepository.findBySlug("objets-decoratifs").orElseThrow();
        Category kitchen = categoryRepository.findBySlug("cuisine").orElseThrow();
        Category glasses = categoryRepository.findBySlug("verres").orElseThrow();

        saveProduct(
            "Porcelain Plates Set", "assiettes-porcelaine",
            "Elegant set of 6 white porcelain plates. Microwave and dishwasher safe.",
            new BigDecimal("450000"), plates,
            "https://images.unsplash.com/photo-1616645512228-5690b6ce7a9d?w=600&h=720&fit=crop", "Porcelain Plates",
            List.of(
                v("Standard", "White",     "#ffffff", 15, null,                    "PLT-PRC-WHT"),
                v("Standard", "Off-White", "#f8f8f8", 25, null,                    "PLT-PRC-OFF")
            ));

        saveProduct(
            "Wooden Kitchen Table", "table-cuisine-bois",
            "Solid oak wood kitchen table. Seats up to 6 people. Modern rustic design.",
            new BigDecimal("6500000"), tables,
            "https://images.unsplash.com/photo-1577140917170-285929fb55b7?w=600&h=720&fit=crop", "Wooden Kitchen Table",
            List.of(
                v("160x90cm", "Natural Oak", "#8b5a2b", 5, null,                   "TBL-OAK-160"),
                v("180x90cm", "Natural Oak", "#8b5a2b", 3, new BigDecimal("7500000"), "TBL-OAK-180")
            ));

        saveProduct(
            "Stainless Steel Cutlery Set", "couverts-acier-inoxydable",
            "24-piece cutlery set. Rust-resistant and dishwasher safe.",
            new BigDecimal("750000"), cutlery,
            "https://images.unsplash.com/photo-1582283584824-32213e4b7bce?w=600&h=720&fit=crop", "Stainless Steel Cutlery",
            List.of(
                v("24 pcs", "Silver",      "#c0c0c0", 20, null,                    "CUT-STL-24"),
                v("24 pcs", "Matte Black", "#2b2b2b", 10, new BigDecimal("850000"), "CUT-BLK-24")
            ));

        saveProduct(
            "Ceramic Decorative Vase", "vase-decoratif-ceramique",
            "Handcrafted ceramic vase. Perfect for fresh or dried flowers.",
            new BigDecimal("1000000"), deco,
            "https://images.unsplash.com/photo-1581783342308-f792dbdd27c5?w=600&h=720&fit=crop", "Ceramic Vase",
            List.of(
                v("Medium", "Beige", "#d1c7b7", 12, null,                          "VAS-CER-BEI-M"),
                v("Large",  "Beige", "#d1c7b7",  8, new BigDecimal("1200000"),     "VAS-CER-BEI-L")
            ));

        saveProduct(
            "Elegant Wall Mirror", "miroir-mural-elegant",
            "Large round wall mirror with a thin gold-finished metal frame.",
            new BigDecimal("1550000"), deco,
            "https://images.unsplash.com/photo-1618220179428-22790b46a0eb?w=600&h=720&fit=crop", "Wall Mirror",
            List.of(
                v("60cm", "Gold", "#d4af37", 10, null,                             "MIR-GLD-60"),
                v("80cm", "Gold", "#d4af37",  5, new BigDecimal("2100000"),        "MIR-GLD-80")
            ));

        saveProduct(
            "Deep Soup Plates", "assiettes-creuses",
            "Set of 4 deep ceramic plates for soups, pasta, and salads.",
            new BigDecimal("350000"), plates,
            "https://images.unsplash.com/photo-1606760227091-3dd870d97f1d?w=600&h=720&fit=crop", "Deep Soup Plates",
            List.of(
                v("Standard", "Terracotta", "#e2725b", 15, null,                   "SPL-TER-STD"),
                v("Standard", "Sage Green", "#9dc183", 20, null,                   "SPL-SAG-STD")
            ));

        saveProduct(
            "Modern Kitchen Chairs", "chaises-de-cuisine",
            "Set of 2 modern kitchen chairs with cushioned seats and wooden legs.",
            new BigDecimal("1850000"), kitchen,
            "https://images.unsplash.com/photo-1503602642458-232111445657?w=600&h=720&fit=crop", "Kitchen Chairs",
            List.of(
                v("Standard", "Light Grey", "#d3d3d3", 12, null,                   "CHR-GRY-STD"),
                v("Standard", "Charcoal",   "#36454f", 18, null,                   "CHR-CHA-STD")
            ));

        saveProduct(
            "Crystal Wine Glasses", "verres-a-vin-cristal",
            "Set of 6 premium crystal wine glasses for your dining table.",
            new BigDecimal("1650000"), glasses,
            "https://images.unsplash.com/photo-1585553616435-2dc0a54e271d?w=600&h=720&fit=crop", "Crystal Wine Glasses",
            List.of(
                v("350ml", "Clear", "#ffffff", 25, null,                           "GLS-WIN-350"),
                v("450ml", "Clear", "#ffffff", 15, new BigDecimal("1850000"),      "GLS-WIN-450")
            ));
    }

    private void saveProduct(String name, String slug, String description,
                             BigDecimal price, Category category,
                             String imageUrl, String imageAlt,
                             List<ProductVariant> variants) {
        Product p = new Product();
        p.setName(name);
        p.setSlug(slug);
        p.setDescription(description);
        p.setBasePrice(price);
        p.setCategory(category);
        p.setActive(true);

        ProductImage img = new ProductImage();
        img.setProduct(p);
        img.setImageUrl(imageUrl);
        img.setAltText(imageAlt);
        img.setMainImage(true);
        img.setSortOrder(1);
        p.setImages(List.of(img));

        variants.forEach(variant -> variant.setProduct(p));
        p.setVariants(variants);

        productRepository.save(p);
    }

    private ProductVariant v(String size, String color, String hex,
                              int stock, BigDecimal priceOverride, String sku) {
        ProductVariant pv = new ProductVariant();
        pv.setSize(size);
        pv.setColor(color);
        pv.setColorHex(hex);
        pv.setStockQuantity(stock);
        pv.setPriceOverride(priceOverride);
        pv.setSku(sku);
        return pv;
    }
}
