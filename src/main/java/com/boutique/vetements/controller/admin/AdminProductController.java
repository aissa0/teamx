package com.boutique.vetements.controller.admin;

import com.boutique.vetements.service.CategoryService;
import com.boutique.vetements.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/produits")
@RequiredArgsConstructor
public class AdminProductController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", productService.findAll());
        model.addAttribute("categories", categoryService.getAllCategories());
        return "admin/products";
    }

    @PostMapping("/toggle/{id}")
    public String toggleActive(@PathVariable Long id) {
        productService.findById(id).ifPresent(p -> {
            p.setActive(!p.isActive());
            productService.save(p);
        });
        return "redirect:/admin/produits";
    }

    @PostMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id) {
        productService.delete(id);
        return "redirect:/admin/produits";
    }
}
