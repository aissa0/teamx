package com.boutique.maison.controller;

import com.boutique.maison.model.*;
import com.boutique.maison.service.OrderService;
import com.boutique.maison.service.CartService;
import com.boutique.maison.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Controller
public class OrderController {
    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    public OrderController(OrderService orderService, CartService cartService, UserService userService) {
        this.orderService = orderService;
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

    @PostMapping("/commander")
    public String checkout(@RequestParam String shippingAddress, Authentication auth, HttpSession session, Model model) {
        User user = getUser(auth);
        
        if (user == null) {
            return "redirect:/login";
        }

        List<CartItem> cartItems = cartService.getCartItems(user, getSessionId(session));
        
        if (cartItems.isEmpty()) {
            model.addAttribute("error", "Votre panier est vide");
            return "redirect:/panier";
        }

        try {
            Order order = orderService.createOrder(user, shippingAddress, cartItems);
            return "redirect:/commande/" + order.getId();
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la création de la commande: " + e.getMessage());
            // Recalculer les données du panier pour éviter un crash de la vue "cart"
            List<CartItem> items = cartService.getCartItems(user, getSessionId(session));
            BigDecimal total = items.stream()
                    .map(i -> i.getVariant().getEffectivePrice().multiply(BigDecimal.valueOf(i.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            model.addAttribute("cartItems", items);
            model.addAttribute("cartTotal", total);
            return "cart";
        }
    }

    @GetMapping("/commande/{id}")
    public String viewOrder(@PathVariable Long id, Authentication auth, Model model) {
        User user = getUser(auth);
        Optional<Order> orderOpt = orderService.getOrderById(id);

        if (orderOpt.isEmpty()) {
            model.addAttribute("error", "Commande non trouvée");
            return "error";
        }

        Order order = orderOpt.get();
        
        // Check if user owns this order or is admin
        if (user == null || (!user.equals(order.getUser()) && !user.getRole().equals(Role.ADMIN))) {
            model.addAttribute("error", "Accès non autorisé");
            return "error";
        }

        List<OrderTracking> tracking = orderService.getOrderTracking(order);

        model.addAttribute("order", order);
        model.addAttribute("tracking", tracking);
        return "order-details";
    }

    @GetMapping("/mes-commandes")
    public String myOrders(Authentication auth, Model model) {
        User user = getUser(auth);
        
        if (user == null) {
            return "redirect:/login";
        }

        List<Order> orders = orderService.getUserOrders(user);
        model.addAttribute("orders", orders);
        return "my-orders";
    }

    @GetMapping("/suivre")
    public String trackOrder(@RequestParam(required = false) String code, Model model) {
        if (code != null && !code.isEmpty()) {
            Optional<Order> orderOpt = orderService.getOrderByTrackingCode(code);
            
            if (orderOpt.isPresent()) {
                Order order = orderOpt.get();
                List<OrderTracking> tracking = orderService.getOrderTracking(order);
                model.addAttribute("order", order);
                model.addAttribute("tracking", tracking);
                model.addAttribute("found", true);
            } else {
                model.addAttribute("error", "Code de suivi non trouvé");
                model.addAttribute("found", false);
            }
        }
        return "track-order";
    }

    @GetMapping("/api/suivi/{trackingCode}")
    @ResponseBody
    public OrderTrackingResponse getOrderTracking(@PathVariable String trackingCode) {
        Optional<Order> orderOpt = orderService.getOrderByTrackingCode(trackingCode);
        
        if (orderOpt.isEmpty()) {
            throw new RuntimeException("Code de suivi introuvable");
        }

        Order order = orderOpt.get();
        List<OrderTracking> tracking = orderService.getOrderTracking(order);
        
        return new OrderTrackingResponse(order, tracking);
    }

    @GetMapping("/api/commandes")
    @ResponseBody
    public List<OrderSummaryResponse> getMyOrdersApi(Authentication auth) {
        User user = getUser(auth);
        if (user == null) {
            throw new RuntimeException("Authentification requise");
        }
        return orderService.getUserOrders(user).stream()
                .map(OrderSummaryResponse::new)
                .collect(Collectors.toList());
    }

    @GetMapping("/api/commandes/{id}")
    @ResponseBody
    public OrderTrackingResponse getOrderDetailsApi(@PathVariable Long id, Authentication auth) {
        User user = getUser(auth);
        Order order = orderService.getOrderById(id)
                .orElseThrow(() -> new RuntimeException("Commande introuvable"));

        // Vérification de sécurité : l'utilisateur doit être le propriétaire ou un admin
        if (user == null || (!user.equals(order.getUser()) && !user.getRole().equals(Role.ADMIN))) {
            throw new RuntimeException("Accès non autorisé");
        }

        List<OrderTracking> tracking = orderService.getOrderTracking(order);
        return new OrderTrackingResponse(order, tracking);
    }

    // DTO for API response
    public static class OrderSummaryResponse {
        public Long id;
        public String trackingCode;
        public String status;
        public String statusLabel;
        public BigDecimal totalAmount;
        public LocalDateTime createdAt;

        public OrderSummaryResponse(Order order) {
            this.id = order.getId();
            this.trackingCode = order.getTrackingCode();
            this.status = order.getStatus().name();
            this.statusLabel = order.getStatus().getLabel();
            this.totalAmount = order.getTotalAmount();
            this.createdAt = order.getCreatedAt();
        }
    }

    public static class OrderTrackingResponse {
        public Long orderId;
        public String trackingCode;
        public String status;
        public String statusLabel;
        public String statusDescription;
        public String shippingAddress;
        public BigDecimal totalAmount;
        public List<TrackingStepResponse> history;

        public OrderTrackingResponse(Order order, List<OrderTracking> tracking) {
            this.orderId = order.getId();
            this.trackingCode = order.getTrackingCode();
            this.status = order.getStatus().name();
            this.statusLabel = order.getStatus().getLabel();
            this.statusDescription = order.getStatus().getDescription();
            this.shippingAddress = order.getShippingAddress();
            this.totalAmount = order.getTotalAmount();
            this.history = tracking.stream()
                    .map(TrackingStepResponse::new)
                    .collect(Collectors.toList());
        }
    }

    public static class TrackingStepResponse {
        public String status;
        public String statusLabel;
        public String description;
        public String location;
        public LocalDateTime timestamp;

        public TrackingStepResponse(OrderTracking tracking) {
            this.status = tracking.getStatus().name();
            this.statusLabel = tracking.getStatus().getLabel();
            this.description = tracking.getDescription();
            this.location = tracking.getLocation();
            this.timestamp = tracking.getTimestamp();
        }
    }
}