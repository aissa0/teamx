package com.boutique.maison.controller;

import com.boutique.maison.model.Product;
import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Controller
public class ProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/catalogue")
    public String catalogue(
            @RequestParam(required = false) Long categorie,
            @RequestParam(required = false) BigDecimal prixMin,
            @RequestParam(required = false) BigDecimal prixMax,
            @RequestParam(required = false) String recherche,
            Model model) {
        model.addAttribute("products", productService.findWithFilters(categorie, prixMin, prixMax, recherche));
        model.addAttribute("categories", categoryService.getRootCategories());
        model.addAttribute("selectedCategory", categorie);
        model.addAttribute("prixMin", prixMin);
        model.addAttribute("prixMax", prixMax);
        model.addAttribute("recherche", recherche);
        return "catalogue";
    }

    @GetMapping("/produit/{slug}")
    public String productDetail(@PathVariable String slug, Model model) {
        Optional<Product> product = productService.findBySlug(slug);
        if (product.isEmpty())
            return "redirect:/catalogue";
        Product p = product.get();
        model.addAttribute("product", p);
        model.addAttribute("relatedProducts", productService.getRelatedProducts(p, 4));
        return "product";
    }
}
