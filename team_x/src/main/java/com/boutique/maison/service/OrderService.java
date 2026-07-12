package com.boutique.maison.service;

import com.boutique.maison.model.*;
import com.boutique.maison.repository.OrderRepository;
import com.boutique.maison.repository.OrderTrackingRepository;
import com.boutique.maison.repository.CartItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderTrackingRepository trackingRepository;
    private final CartItemRepository cartItemRepository;

    public OrderService(OrderRepository orderRepository,
                        OrderTrackingRepository trackingRepository,
                        CartItemRepository cartItemRepository) {
        this.orderRepository = orderRepository;
        this.trackingRepository = trackingRepository;
        this.cartItemRepository = cartItemRepository;
    }

    @Transactional
    public Order createOrder(User user, String shippingAddress, List<CartItem> cartItems) {
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Le panier est vide");
        }

        Order order = new Order();
        order.setUser(user);
        order.setShippingAddress(shippingAddress);
        order.setStatus(OrderStatus.PENDING);

        // Calculate total
        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> items = new java.util.ArrayList<>();
        for (CartItem cartItem : cartItems) {
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setVariant(cartItem.getVariant());
            item.setQuantity(cartItem.getQuantity());
            item.setUnitPrice(cartItem.getVariant().getEffectivePrice());
            
            BigDecimal itemTotal = cartItem.getVariant().getEffectivePrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(itemTotal);
            items.add(item);
        }
        
        order.setTotalAmount(total);
        order.setItems(items);

        Order savedOrder = orderRepository.save(order);

        // Create initial tracking entry
        OrderTracking tracking = new OrderTracking(
            savedOrder,
            OrderStatus.PENDING,
            "Votre commande a été confirmée",
            "Centre de traitement des commandes"
        );
        trackingRepository.save(tracking);

        // Clear cart for the user
        cartItemRepository.deleteByUser(user);

        return savedOrder;
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus newStatus, String description, String location) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Commande introuvable"));

        order.setStatus(newStatus);
        orderRepository.save(order);

        OrderTracking tracking = new OrderTracking(order, newStatus, description, location);
        trackingRepository.save(tracking);
    }

    public Optional<Order> getOrderByTrackingCode(String trackingCode) {
        return orderRepository.findByTrackingCode(trackingCode);
    }

    public List<Order> getUserOrders(User user) {
        return orderRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }

    public List<OrderTracking> getOrderTracking(Order order) {
        return trackingRepository.findByOrderOrderByTimestampDesc(order);
    }

    public List<Order> getRecentOrders() {
        return orderRepository.findTop5ByOrderByCreatedAtDesc();
    }
}
