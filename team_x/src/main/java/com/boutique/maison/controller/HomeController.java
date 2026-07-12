package com.boutique.maison.controller;

import com.boutique.maison.service.CategoryService;
import com.boutique.maison.service.HeroSlideService;
import com.boutique.maison.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ProductService productService;
    private final CategoryService categoryService;
    private final HeroSlideService heroSlideService;

    public HomeController(ProductService productService, CategoryService categoryService, HeroSlideService heroSlideService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.heroSlideService = heroSlideService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", productService.getLatestProducts());
        model.addAttribute("categories", categoryService.getRootCategories());
        model.addAttribute("heroSlides", heroSlideService.getActiveSlides());
        return "index";
    }
}
