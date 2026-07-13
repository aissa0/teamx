package com.boutique.maison.service;

import com.boutique.maison.model.CartItem;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.model.User;
import com.boutique.maison.repository.CartItemRepository;
import com.boutique.maison.repository.ProductVariantRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class CartService {
    private final CartItemRepository cartItemRepository;
    private final ProductVariantRepository productVariantRepository;

    public CartService(CartItemRepository cartItemRepository,
                       ProductVariantRepository productVariantRepository) {
        this.cartItemRepository = cartItemRepository;
        this.productVariantRepository = productVariantRepository;
    }

    public List<CartItem> getCartItems(User user, String sessionId) {
        if (user != null)
            return cartItemRepository.findByUser(user);
        return cartItemRepository.findBySessionId(sessionId);
    }

    public int getCartCount(User user, String sessionId) {
        return getCartItems(user, sessionId).stream().mapToInt(CartItem::getQuantity).sum();
    }

    @Transactional
    public void addToCart(User user, String sessionId, Long variantId, int quantity) {
        ProductVariant variant = productVariantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Variante introuvable"));

        Optional<CartItem> existing = user != null
                ? cartItemRepository.findByUserAndVariantId(user, variantId)
                : cartItemRepository.findBySessionIdAndVariantId(sessionId, variantId);

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(item.getQuantity() + quantity);
            cartItemRepository.save(item);
        } else {
            CartItem item = new CartItem();
            item.setUser(user);
            item.setSessionId(sessionId);
            item.setVariant(variant);
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    @Transactional
    public void removeFromCart(Long cartItemId, User user, String sessionId) {
        cartItemRepository.findById(cartItemId).ifPresent(item -> {
            boolean ownsItem = (user != null && user.equals(item.getUser()))
                    || (sessionId != null && sessionId.equals(item.getSessionId()));
            if (ownsItem) {
                cartItemRepository.deleteById(cartItemId);
            }
        });
    }

    @Transactional
    public void clearCart(User user, String sessionId) {
        if (user != null)
            cartItemRepository.deleteByUser(user);
        else
            cartItemRepository.deleteBySessionId(sessionId);
    }
}
