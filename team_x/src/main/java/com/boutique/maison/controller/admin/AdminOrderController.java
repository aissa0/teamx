package com.boutique.maison.controller.admin;

import com.boutique.maison.model.Order;
import com.boutique.maison.model.OrderStatus;
import com.boutique.maison.service.OrderService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@Controller
@RequestMapping("/admin/commandes")
@PreAuthorize("hasRole('ADMIN')")
public class AdminOrderController {
    private final OrderService orderService;

    public AdminOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String listOrders(Model model) {
        model.addAttribute("orders", orderService.getRecentOrders());
        return "admin/orders-list";
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id, Model model) {
        Optional<Order> orderOpt = orderService.getOrderById(id);
        if (orderOpt.isEmpty()) {
            return "error";
        }

        Order order = orderOpt.get();
        model.addAttribute("order", order);
        model.addAttribute("tracking", orderService.getOrderTracking(order));
        model.addAttribute("statuses", OrderStatus.values());
        return "admin/order-detail";
    }

    @PostMapping("/{id}/status")
    public String updateOrderStatus(@PathVariable Long id,
                                     @RequestParam OrderStatus status,
                                     @RequestParam String description,
                                     @RequestParam String location) {
        orderService.updateOrderStatus(id, status, description, location);
        return "redirect:/admin/commandes/" + id;
    }
}
