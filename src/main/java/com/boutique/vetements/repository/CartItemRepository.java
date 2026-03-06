package com.boutique.vetements.repository;

import com.boutique.vetements.model.CartItem;
import com.boutique.vetements.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByUser(User user);

    List<CartItem> findBySessionId(String sessionId);

    Optional<CartItem> findByUserAndVariantId(User user, Long variantId);

    Optional<CartItem> findBySessionIdAndVariantId(String sessionId, Long variantId);

    void deleteByUser(User user);

    void deleteBySessionId(String sessionId);
}
