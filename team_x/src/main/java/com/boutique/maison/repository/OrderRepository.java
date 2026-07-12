package com.boutique.maison.repository;

import com.boutique.maison.model.Order;
import com.boutique.maison.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
    List<Order> findTop5ByOrderByCreatedAtDesc();
    Optional<Order> findByTrackingCode(String trackingCode);
}
