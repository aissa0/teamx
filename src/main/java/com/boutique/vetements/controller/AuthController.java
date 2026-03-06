package com.boutique.vetements.controller;

import com.boutique.vetements.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @GetMapping("/connexion")
    public String login(@RequestParam(required = false) String erreur,
            @RequestParam(required = false) String registered, Model model) {
        if (erreur != null)
            model.addAttribute("erreur", "Email ou mot de passe incorrect.");
        if (registered != null)
            model.addAttribute("success", "Inscription réussie ! Connectez-vous.");
        return "login";
    }

    @GetMapping("/inscription")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/inscription")
    public String register(@RequestParam String email, @RequestParam String password,
            @RequestParam String prenom, @RequestParam String nom, Model model) {
        try {
            userService.register(email, password, prenom, nom);
            return "redirect:/connexion?registered=true";
        } catch (Exception e) {
            model.addAttribute("erreur", e.getMessage());
            return "register";
        }
    }
}
