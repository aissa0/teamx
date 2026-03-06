package com.boutique.vetements.controller;

import com.boutique.vetements.service.CategoryService;
import com.boutique.vetements.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProductService productService;
    private final CategoryService categoryService;

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getLatestProducts());
        model.addAttribute("categories", categoryService.getRootCategories());
        return "index";
    }
}
