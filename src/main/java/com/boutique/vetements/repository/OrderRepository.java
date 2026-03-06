package com.boutique.vetements.repository;

import com.boutique.vetements.model.Order;
import com.boutique.vetements.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUserOrderByCreatedAtDesc(User user);
}
