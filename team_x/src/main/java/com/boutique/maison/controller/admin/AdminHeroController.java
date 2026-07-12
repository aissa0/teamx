package com.boutique.maison.controller.admin;

import com.boutique.maison.model.HeroSlide;
import com.boutique.maison.service.HeroSlideService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.util.Base64;

@Controller
@RequestMapping("/admin/hero-slides")
public class AdminHeroController {

    private static final Logger log = LoggerFactory.getLogger(AdminHeroController.class);

    private final HeroSlideService heroSlideService;

    public AdminHeroController(HeroSlideService heroSlideService) {
        this.heroSlideService = heroSlideService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("slides", heroSlideService.findAll());
        return "admin/hero-slides";
    }

    @GetMapping("/creer")
    public String showCreateForm(Model model) {
        model.addAttribute("slide", new HeroSlide());
        model.addAttribute("formTitle", "Add Hero Slide");
        model.addAttribute("formAction", "/admin/hero-slides/creer");
        return "admin/hero-slide-form";
    }

    @Transactional
    @PostMapping("/creer")
    public String create(
            @RequestParam String title,
            @RequestParam(required = false) String subtitle,
            @RequestParam(required = false) String eyebrow,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) String button1Text,
            @RequestParam(required = false) String button1Link,
            @RequestParam(required = false) String button2Text,
            @RequestParam(required = false) String button2Link,
            @RequestParam(defaultValue = "0") int sortOrder,
            RedirectAttributes ra) {

        String resolvedUrl = resolveImage(imageFile, imageUrl);
        if (resolvedUrl == null || resolvedUrl.isBlank()) {
            ra.addFlashAttribute("erreur", "Please provide an image (URL or file upload).");
            return "redirect:/admin/hero-slides/creer";
        }

        HeroSlide slide = new HeroSlide();
        slide.setTitle(title.trim());
        slide.setSubtitle(subtitle);
        slide.setEyebrow(eyebrow);
        slide.setImageUrl(resolvedUrl);
        slide.setAltText(altText != null && !altText.isBlank() ? altText.trim() : title.trim());
        slide.setButton1Text(button1Text);
        slide.setButton1Link(button1Link);
        slide.setButton2Text(button2Text);
        slide.setButton2Link(button2Link);
        slide.setSortOrder(sortOrder);
        slide.setActive(true);

        heroSlideService.save(slide);
        ra.addFlashAttribute("success", "✅ Hero slide \"" + title.trim() + "\" added successfully!");
        return "redirect:/admin/hero-slides";
    }

    @GetMapping("/modifier/{id}")
    public String showEditForm(@PathVariable Long id, Model model) {
        return heroSlideService.findById(id).map(slide -> {
            model.addAttribute("slide", slide);
            model.addAttribute("formTitle", "Edit Hero Slide");
            model.addAttribute("formAction", "/admin/hero-slides/modifier/" + id);
            return "admin/hero-slide-form";
        }).orElse("redirect:/admin/hero-slides");
    }

    @Transactional
    @PostMapping("/modifier/{id}")
    public String update(
            @PathVariable Long id,
            @RequestParam String title,
            @RequestParam(required = false) String subtitle,
            @RequestParam(required = false) String eyebrow,
            @RequestParam(required = false) String imageUrl,
            @RequestParam(required = false) MultipartFile imageFile,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) String button1Text,
            @RequestParam(required = false) String button1Link,
            @RequestParam(required = false) String button2Text,
            @RequestParam(required = false) String button2Link,
            @RequestParam(defaultValue = "0") int sortOrder,
            RedirectAttributes ra) {

        boolean found = heroSlideService.findById(id).map(slide -> {
            slide.setTitle(title.trim());
            slide.setSubtitle(subtitle);
            slide.setEyebrow(eyebrow);

            String resolvedUrl = resolveImage(imageFile, imageUrl);
            if (resolvedUrl != null && !resolvedUrl.isBlank()) {
                slide.setImageUrl(resolvedUrl);
            }

            slide.setAltText(altText != null && !altText.isBlank() ? altText.trim() : title.trim());
            slide.setButton1Text(button1Text);
            slide.setButton1Link(button1Link);
            slide.setButton2Text(button2Text);
            slide.setButton2Link(button2Link);
            slide.setSortOrder(sortOrder);

            heroSlideService.save(slide);
            return true;
        }).orElse(false);

        if (found) {
            ra.addFlashAttribute("success", "✅ Hero slide updated successfully!");
        } else {
            ra.addFlashAttribute("erreur", "Slide not found.");
        }
        return "redirect:/admin/hero-slides";
    }

    @Transactional
    @PostMapping("/toggle/{id}")
    public String toggleActive(@PathVariable Long id) {
        heroSlideService.findById(id).ifPresent(s -> {
            s.setActive(!s.isActive());
            heroSlideService.save(s);
        });
        return "redirect:/admin/hero-slides";
    }

    @Transactional
    @PostMapping("/supprimer/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        heroSlideService.delete(id);
        ra.addFlashAttribute("success", "🗑️ Hero slide deleted.");
        return "redirect:/admin/hero-slides";
    }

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
}