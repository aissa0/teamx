package com.boutique.vetements.controller.admin;

import com.boutique.vetements.model.*;
import com.boutique.vetements.repository.ProductVariantRepository;
import com.boutique.vetements.service.CategoryService;
import com.boutique.vetements.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin/produits")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final ProductVariantRepository variantRepository;

    /* ─── List ─────────────────────────────────────────────── */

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
        model.addAttribute("formTitle", "Add New Product");
        model.addAttribute("formAction", "/admin/produits/creer");
        return "admin/product-form";
    }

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
            RedirectAttributes ra) {

        Product product = new Product();
        product.setName(name);
        // Auto-generate slug from name
        product.setSlug(name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                + "-" + System.currentTimeMillis());
        product.setDescription(description);
        product.setBasePrice(basePrice);
        product.setActive(true);

        if (categoryId != null) {
            categoryService.getAllCategories().stream()
                    .filter(c -> c.getId().equals(categoryId))
                    .findFirst()
                    .ifPresent(product::setCategory);
        }

        Product saved = productService.save(product);

        // Resolve image — uploaded file takes priority over URL
        String resolvedImageUrl = resolveImageUrl(imageFile, imageUrl);

        // Add main image
        if (resolvedImageUrl != null && !resolvedImageUrl.isBlank()) {
            ProductImage img = new ProductImage();
            img.setProduct(saved);
            img.setImageUrl(resolvedImageUrl);
            img.setAltText(imageAlt != null && !imageAlt.isBlank() ? imageAlt.trim() : name);
            img.setMainImage(true);
            img.setSortOrder(1);
            List<ProductImage> images = new ArrayList<>();
            images.add(img);
            saved.setImages(images);
            productService.save(saved);
        }

        // Add variants (sizes)
        if (sizeName != null && !sizeName.isEmpty()) {
            List<ProductVariant> variants = new ArrayList<>();
            for (int i = 0; i < sizeName.size(); i++) {
                String sz = sizeName.get(i);
                if (sz == null || sz.isBlank())
                    continue;
                ProductVariant v = new ProductVariant();
                v.setProduct(saved);
                v.setSize(sz.trim());
                v.setColor(sizeColor != null && i < sizeColor.size() ? sizeColor.get(i) : "");
                v.setStockQuantity(sizeStock != null && i < sizeStock.size()
                        ? sizeStock.get(i)
                        : 10);
                v.setSku("SKU-" + saved.getId() + "-" + i);
                variants.add(v);
            }
            saved.setVariants(variants);
            productService.save(saved);
        }

        ra.addFlashAttribute("success", "✅ Product \"" + name + "\" added successfully!");
        return "redirect:/admin/produits";
    }

    /* ─── Edit ─────────────────────────────────────────────── */

    @GetMapping("/modifier/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        return productService.findById(id).map(product -> {
            model.addAttribute("product", product);
            model.addAttribute("categories", categoryService.getAllCategories());
            model.addAttribute("formTitle", "Edit Product");
            model.addAttribute("formAction", "/admin/produits/modifier/" + id);
            return "admin/product-form";
        }).orElse("redirect:/admin/produits");
    }

    @PostMapping("/modifier/{id}")
    public String updateProduct(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam BigDecimal basePrice,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) String imageAlt,
            RedirectAttributes ra) {

        productService.findById(id).ifPresent(product -> {
            product.setName(name);
            product.setDescription(description);
            product.setBasePrice(basePrice);

            if (categoryId != null) {
                categoryService.getAllCategories().stream()
                        .filter(c -> c.getId().equals(categoryId))
                        .findFirst()
                        .ifPresent(product::setCategory);
            }

            // Update main image if provided
            if (imageUrl != null && !imageUrl.isBlank()) {
                List<ProductImage> images = product.getImages();
                if (images == null || images.isEmpty()) {
                    images = new ArrayList<>();
                    product.setImages(images);
                }
                if (!images.isEmpty()) {
                    images.get(0).setImageUrl(imageUrl.trim());
                    if (imageAlt != null && !imageAlt.isBlank())
                        images.get(0).setAltText(imageAlt.trim());
                } else {
                    ProductImage img = new ProductImage();
                    img.setProduct(product);
                    img.setImageUrl(imageUrl.trim());
                    img.setAltText(imageAlt != null ? imageAlt.trim() : name);
                    img.setMainImage(true);
                    img.setSortOrder(1);
                    images.add(img);
                }
            }

            productService.save(product);
        });

        ra.addFlashAttribute("success", "✅ Product updated successfully!");
        return "redirect:/admin/produits";
    }

    /* ─── Stock Update ─────────────────────────────────────────────── */

    @PostMapping("/stock/{productId}")
    public String updateStock(
            @PathVariable Long productId,
            @RequestParam List<Long> variantId,
            @RequestParam List<Integer> newStock,
            RedirectAttributes ra) {

        for (int i = 0; i < variantId.size(); i++) {
            final int idx = i;
            variantRepository.findById(java.util.Objects.requireNonNull(variantId.get(i))).ifPresent(v -> {
                v.setStockQuantity(newStock.get(idx));
                variantRepository.save(v);
            });
        }
        ra.addFlashAttribute("success", "✅ Stock quantities updated!");
        return "redirect:/admin/produits/modifier/" + productId;
    }

    /* ─── Toggle / Delete ─────────────────────────────────────────────── */

    @PostMapping("/toggle/{id}")
    public String toggleActive(@PathVariable Long id) {
        productService.findById(id).ifPresent(p -> {
            p.setActive(!p.isActive());
            productService.save(p);
        });
        return "redirect:/admin/produits";
    }

    @PostMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        productService.delete(id);
        ra.addFlashAttribute("success", "🗑️ Product deleted.");
        return "redirect:/admin/produits";
    }

    /* ─── Helper: File Upload ─────────────────────────────────────── */

    private String resolveImageUrl(MultipartFile file, String urlFallback) {
        if (file != null && !file.isEmpty()) {
            try {
                // Ensure upload directory exists
                String uploadDir = "src/main/resources/static/uploads/";
                Path uploadPath = Paths.get(uploadDir);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }

                // Keep original extension
                String originalFilename = file.getOriginalFilename();
                String ext = originalFilename != null && originalFilename.contains(".")
                        ? originalFilename.substring(originalFilename.lastIndexOf("."))
                        : ".jpg";

                String filename = UUID.randomUUID().toString() + ext;
                Path filePath = uploadPath.resolve(filename);
                Files.copy(file.getInputStream(), filePath);

                // Return relative path for frontend
                return "/uploads/" + filename;

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return urlFallback;
    }
}
