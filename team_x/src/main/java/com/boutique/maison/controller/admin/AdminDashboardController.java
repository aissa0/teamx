package com.boutique.maison.controller.admin;

import com.boutique.maison.repository.OrderRepository;
import com.boutique.maison.repository.ProductRepository;
import com.boutique.maison.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public AdminDashboardController(ProductRepository productRepository,
                                    UserRepository userRepository,
                                    OrderRepository orderRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping({ "", "/" })
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productRepository.count());
        model.addAttribute("totalUsers", userRepository.count());
        model.addAttribute("totalOrders", orderRepository.count());
        model.addAttribute("recentOrders", orderRepository.findTop5ByOrderByCreatedAtDesc());
        return "admin/dashboard";
    }
}
