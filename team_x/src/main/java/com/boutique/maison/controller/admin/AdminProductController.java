package com.boutique.maison.controller.admin;

import com.boutique.maison.model.Product;
import com.boutique.maison.model.ProductImage;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.repository.ProductVariantRepository;
import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.ProductService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Controller
@RequestMapping("/admin/produits")
public class AdminProductController {

    private static final Logger log = LoggerFactory.getLogger(AdminProductController.class);

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ProductVariantRepository variantRepository;

    public AdminProductController(ProductService productService,
                                  CategoryService categoryService,
                                  ProductVariantRepository variantRepository) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.variantRepository = variantRepository;
    }

    /* ─── List ──────────────────────────────────────────────── */

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/products";
    }

    /* ─── Create ─────────────────────────────────────────────── */

    @GetMapping("/creer")
    public String showCreateForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("formTitle", "Ajouter un produit");
        model.addAttribute("formAction", "/admin/produits/creer");
        return "admin/product-form";
    }

    @Transactional
    @PostMapping("/creer")
    public String createProduct(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal basePrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) String imageAlt,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) List<String> sizeName,
            @RequestParam(required = false) List<String> sizeColor,
            @RequestParam(required = false) List<Integer> sizeStock,
            @RequestParam(required = false) List<MultipartFile> galleryFiles,
            @RequestParam(required = false) List<String> galleryUrls,
            @RequestParam(required = false) List<String> galleryAlts,
            RedirectAttributes ra) {

        Product product = new Product();
        product.setName(name.trim());
        product.setSlug(generateSlug(name));
        product.setDescription(description);
        product.setBasePrice(basePrice);
        product.setActive(true);

        if (categoryId != null) {
            categoryService.findById(categoryId).ifPresent(product::setCategory);
        }

        Product saved = productService.save(product);

        // Save main image
        String resolvedUrl = resolveImage(imageFile, imageUrl);
        List<ProductImage> allImages = new ArrayList<>();
        if (resolvedUrl != null && !resolvedUrl.isBlank()) {
            ProductImage img = new ProductImage();
            img.setProduct(saved);
            img.setImageUrl(resolvedUrl);
            img.setAltText(imageAlt != null && !imageAlt.isBlank() ? imageAlt.trim() : name.trim());
            img.setMainImage(true);
            img.setSortOrder(1);
            allImages.add(img);
        }

        // Save gallery images
        int sortOrder = 2;
        if (galleryFiles != null || galleryUrls != null) {
            int fileIdx = 0;
            int urlIdx = 0;

            // Process gallery files
            if (galleryFiles != null) {
                for (MultipartFile gf : galleryFiles) {
                    if (gf != null && !gf.isEmpty()) {
                        String gfUrl = resolveImage(gf, null);
                        if (gfUrl != null) {
                            ProductImage img = new ProductImage();
                            img.setProduct(saved);
                            img.setImageUrl(gfUrl);
                            img.setAltText(galleryAlts != null && fileIdx < galleryAlts.size() ? galleryAlts.get(fileIdx) : name.trim());
                            img.setMainImage(false);
                            img.setSortOrder(sortOrder++);
                            allImages.add(img);
                        }
                    }
                    fileIdx++;
                }
            }

            // Process gallery URLs
            if (galleryUrls != null) {
                for (String gu : galleryUrls) {
                    if (gu != null && !gu.isBlank()) {
                        ProductImage img = new ProductImage();
                        img.setProduct(saved);
                        img.setImageUrl(gu.trim());
                        img.setAltText(galleryAlts != null && urlIdx < galleryAlts.size() ? galleryAlts.get(urlIdx) : name.trim());
                        img.setMainImage(false);
                        img.setSortOrder(sortOrder++);
                        allImages.add(img);
                    }
                    urlIdx++;
                }
            }
        }

        if (!allImages.isEmpty()) {
            saved.setImages(allImages);
            productService.save(saved);
        }

        if (sizeName != null && !sizeName.isEmpty()) {
            List<ProductVariant> variants = new ArrayList<>();
            for (int i = 0; i < sizeName.size(); i++) {
                String sz = sizeName.get(i);
                if (sz == null || sz.isBlank()) continue;
                ProductVariant v = new ProductVariant();
                v.setProduct(saved);
                v.setSize(sz.trim());
                v.setColor(sizeColor != null && i < sizeColor.size() ? sizeColor.get(i) : "");
                v.setStockQuantity(sizeStock != null && i < sizeStock.size() ? sizeStock.get(i) : 10);
                v.setSku("SKU-" + saved.getId() + "-" + i);
                variants.add(v);
            }
            saved.setVariants(variants);
            productService.save(saved);
        }

        ra.addFlashAttribute("success", "✅ Produit \"" + name.trim() + "\" ajouté avec succès !");
        return "redirect:/admin/produits";
    }

    /* ─── Edit ──────────────────────────────────────────────── */

    @GetMapping("/modifier/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        return productService.findById(id).map(product -> {
            model.addAttribute("product", product);
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("formTitle", "Modifier le produit");
            model.addAttribute("formAction", "/admin/produits/modifier/" + id);
            return "admin/product-form";
        }).orElse("redirect:/admin/produits");
    }

    @Transactional
    @PostMapping("/modifier/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal basePrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) String imageAlt,
            @RequestParam(required = false) MultipartFile imageFile,
            RedirectAttributes ra) {

        boolean found = productService.findById(id).map(product -> {
            product.setName(name.trim());
            product.setDescription(description);
            product.setBasePrice(basePrice);

            if (categoryId != null) {
                categoryService.findById(categoryId).ifPresent(product::setCategory);
            }

            String resolvedUrl = resolveImage(imageFile, imageUrl);
            if (resolvedUrl != null && !resolvedUrl.isBlank()) {
                List<ProductImage> images = product.getImages();
                if (images != null && !images.isEmpty()) {
                    images.get(0).setImageUrl(resolvedUrl);
                    if (imageAlt != null && !imageAlt.isBlank())
                        images.get(0).setAltText(imageAlt.trim());
                } else {
                    ProductImage img = new ProductImage();
                    img.setProduct(product);
                    img.setImageUrl(resolvedUrl);
                    img.setAltText(imageAlt != null && !imageAlt.isBlank() ? imageAlt.trim() : name.trim());
                    img.setMainImage(true);
                    img.setSortOrder(1);
                    List<ProductImage> newImages = new ArrayList<>();
                    newImages.add(img);
                    product.setImages(newImages);
                }
            }

            productService.save(product);
            return true;
        }).orElse(false);

        if (found) {
            ra.addFlashAttribute("success", "✅ Produit mis à jour avec succès !");
        } else {
            ra.addFlashAttribute("erreur", "Produit introuvable.");
        }
        return "redirect:/admin/produits";
    }

    /* ─── Stock Update ──────────────────────────────────────── */

    @Transactional
    @PostMapping("/stock/{productId}")
    public String updateStock(
            @PathVariable Long productId,
            @RequestParam List<Long> variantId,
            @RequestParam List<Integer> newStock,
            RedirectAttributes ra) {

        for (int i = 0; i < variantId.size(); i++) {
            if (i >= newStock.size()) break;
            final int idx = i;
            variantRepository.findById(variantId.get(i)).ifPresent(v -> {
                v.setStockQuantity(newStock.get(idx));
                variantRepository.save(v);
            });
        }
        ra.addFlashAttribute("success", "✅ Stocks mis à jour !");
        return "redirect:/admin/produits/modifier/" + productId;
    }

    /* ─── Toggle / Delete ───────────────────────────────────── */

    @Transactional
    @PostMapping("/toggle/{id}")
    public String toggleActive(@PathVariable Long id) {
        productService.findById(id).ifPresent(p -> {
            p.setActive(!p.isActive());
            productService.save(p);
        });
        return "redirect:/admin/produits";
    }

    @Transactional
    @PostMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        productService.delete(id);
        ra.addFlashAttribute("success", "🗑️ Produit supprimé.");
        return "redirect:/admin/produits";
    }

    /* ─── Helpers ───────────────────────────────────────────── */

    /**
     * Converts the uploaded image file to a Base64 data URL stored directly in the
     * database — no filesystem required, works with any image type (JPG, PNG,
     * WebP, screenshots, phone photos...).
     * Falls back to the URL string if no file is provided.
     */
    private String resolveImage(MultipartFile file, String urlFallback) {
        if (file != null && !file.isEmpty()) {
            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                log.warn("Fichier rejeté : type non image : {}", contentType);
                return urlFallback;
            }
            try {
                byte[] bytes = file.getBytes();
                String base64 = Base64.getEncoder().encodeToString(bytes);
                return "data:" + contentType + ";base64," + base64;
            } catch (IOException e) {
                log.error("Erreur lecture image : {}", e.getMessage());
            }
        }
        return (urlFallback != null && !urlFallback.isBlank()) ? urlFallback.trim() : null;
    }

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "")
                + "-" + System.currentTimeMillis();
    }
}
