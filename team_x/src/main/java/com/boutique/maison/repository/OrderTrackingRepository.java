package com.boutique.maison.repository;

import com.boutique.maison.model.Order;
import com.boutique.maison.model.OrderTracking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderTrackingRepository extends JpaRepository<OrderTracking, Long> {
    List<OrderTracking> findByOrderOrderByTimestampDesc(Order order);
    List<OrderTracking> findByOrder(Order order);
}
