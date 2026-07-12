package com.boutique.maison.controller;

import com.boutique.maison.model.CartItem;
import com.boutique.maison.model.User;
import com.boutique.maison.service.CartService;
import com.boutique.maison.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Controller
public class CartController {
    private final CartService cartService;
    private final UserService userService;

    public CartController(CartService cartService, UserService userService) {
        this.cartService = cartService;
        this.userService = userService;
    }

    private User getUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName()))
            return null;
        return userService.findByEmail(auth.getName()).orElse(null);
    }

    private String getSessionId(HttpSession session) {
        String sid = (String) session.getAttribute("cartSessionId");
        if (sid == null) {
            sid = UUID.randomUUID().toString();
            session.setAttribute("cartSessionId", sid);
        }
        return sid;
    }

    @GetMapping("/panier")
    public String cart(Model model, Authentication auth, HttpSession session) {
        User user = getUser(auth);
        List<CartItem> items = cartService.getCartItems(user, getSessionId(session));
        BigDecimal total = items.stream()
                .map(i -> i.getVariant().getEffectivePrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("cartItems", items);
        model.addAttribute("cartTotal", total);
        return "cart";
    }

    @PostMapping("/panier/ajouter")
    public String addToCart(@RequestParam Long variantId, @RequestParam(defaultValue = "1") int quantite,
            Authentication auth, HttpSession session) {
        if (quantite < 1) quantite = 1;
        cartService.addToCart(getUser(auth), getSessionId(session), variantId, quantite);
        return "redirect:/panier";
    }

    @PostMapping("/panier/supprimer/{id}")
    public String removeFromCart(@PathVariable Long id, Authentication auth, HttpSession session) {
        cartService.removeFromCart(id, getUser(auth), getSessionId(session));
        return "redirect:/panier";
    }
}
