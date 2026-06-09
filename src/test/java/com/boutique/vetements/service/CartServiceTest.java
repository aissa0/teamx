package com.boutique.vetements.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.boutique.maison.model.CartItem;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.model.User;
import com.boutique.maison.repository.CartItemRepository;
import com.boutique.maison.repository.ProductVariantRepository;
import com.boutique.maison.service.CartService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    private CartItemRepository cartItemRepository;

    @Mock
    private ProductVariantRepository productVariantRepository;

    @InjectMocks
    private CartService cartService;

    private User user;
    private ProductVariant variant;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setEmail("client@test.com");

        variant = new ProductVariant();
        variant.setId(1L);
        variant.setSku("SKU-001");
    }

    // ── getCartItems ────────────────────────────────────────────

    @Test
    void getCartItems_byUser_whenAuthenticated() {
        CartItem item = new CartItem();
        when(cartItemRepository.findByUser(user)).thenReturn(List.of(item));

        List<CartItem> result = cartService.getCartItems(user, "session-xyz");

        assertThat(result).hasSize(1);
        verify(cartItemRepository).findByUser(user);
        verify(cartItemRepository, never()).findBySessionId(any());
    }

    @Test
    void getCartItems_bySession_whenAnonymous() {
        CartItem item = new CartItem();
        when(cartItemRepository.findBySessionId("session-xyz")).thenReturn(List.of(item));

        List<CartItem> result = cartService.getCartItems(null, "session-xyz");

        assertThat(result).hasSize(1);
        verify(cartItemRepository).findBySessionId("session-xyz");
        verify(cartItemRepository, never()).findByUser(any());
    }

    // ── getCartCount ────────────────────────────────────────────

    @Test
    void getCartCount_sumsQuantities() {
        CartItem item1 = new CartItem();
        item1.setQuantity(2);
        CartItem item2 = new CartItem();
        item2.setQuantity(3);
        when(cartItemRepository.findByUser(user)).thenReturn(List.of(item1, item2));

        int count = cartService.getCartCount(user, null);

        assertThat(count).isEqualTo(5);
    }

    @Test
    void getCartCount_returnsZero_whenCartEmpty() {
        when(cartItemRepository.findByUser(user)).thenReturn(List.of());

        assertThat(cartService.getCartCount(user, null)).isZero();
    }

    // ── addToCart ───────────────────────────────────────────────

    @Test
    void addToCart_createsNewItem_whenNoneExists() {
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
        when(cartItemRepository.findByUserAndVariantId(user, 1L)).thenReturn(Optional.empty());

        cartService.addToCart(user, null, 1L, 2);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(captor.capture());
        assertThat(captor.getValue().getQuantity()).isEqualTo(2);
        assertThat(captor.getValue().getUser()).isSameAs(user);
        assertThat(captor.getValue().getVariant()).isSameAs(variant);
    }

    @Test
    void addToCart_incrementsQuantity_whenItemAlreadyExists() {
        CartItem existing = new CartItem();
        existing.setQuantity(1);
        existing.setVariant(variant);
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
        when(cartItemRepository.findByUserAndVariantId(user, 1L)).thenReturn(Optional.of(existing));

        cartService.addToCart(user, null, 1L, 3);

        assertThat(existing.getQuantity()).isEqualTo(4);
        verify(cartItemRepository).save(existing);
    }

    @Test
    void addToCart_forAnonymous_usesSessionId() {
        when(productVariantRepository.findById(1L)).thenReturn(Optional.of(variant));
        when(cartItemRepository.findBySessionIdAndVariantId("session-abc", 1L))
                .thenReturn(Optional.empty());

        cartService.addToCart(null, "session-abc", 1L, 1);

        ArgumentCaptor<CartItem> captor = ArgumentCaptor.forClass(CartItem.class);
        verify(cartItemRepository).save(captor.capture());
        assertThat(captor.getValue().getSessionId()).isEqualTo("session-abc");
        assertThat(captor.getValue().getUser()).isNull();
    }

    @Test
    void addToCart_throwsException_whenVariantNotFound() {
        when(productVariantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addToCart(user, null, 99L, 1))
                .isInstanceOf(RuntimeException.class);
    }

    // ── removeFromCart ──────────────────────────────────────────

    @Test
    void removeFromCart_deletesItem_whenUserOwnsIt() {
        CartItem item = new CartItem();
        item.setId(10L);
        item.setUser(user);
        when(cartItemRepository.findById(10L)).thenReturn(Optional.of(item));

        cartService.removeFromCart(10L, user, null);

        verify(cartItemRepository).deleteById(10L);
    }

    @Test
    void removeFromCart_deletesItem_whenSessionOwnsIt() {
        CartItem item = new CartItem();
        item.setId(10L);
        item.setSessionId("session-abc");
        when(cartItemRepository.findById(10L)).thenReturn(Optional.of(item));

        cartService.removeFromCart(10L, null, "session-abc");

        verify(cartItemRepository).deleteById(10L);
    }

    @Test
    void removeFromCart_doesNotDelete_whenOwnershipFails() {
        User otherUser = new User();
        otherUser.setEmail("other@test.com");

        CartItem item = new CartItem();
        item.setId(10L);
        item.setUser(otherUser);
        when(cartItemRepository.findById(10L)).thenReturn(Optional.of(item));

        cartService.removeFromCart(10L, user, "wrong-session");

        verify(cartItemRepository, never()).deleteById(any());
    }

    // ── clearCart ───────────────────────────────────────────────

    @Test
    void clearCart_byUser_whenAuthenticated() {
        cartService.clearCart(user, "session-xyz");

        verify(cartItemRepository).deleteByUser(user);
        verify(cartItemRepository, never()).deleteBySessionId(any());
    }

    @Test
    void clearCart_bySession_whenAnonymous() {
        cartService.clearCart(null, "session-xyz");

        verify(cartItemRepository).deleteBySessionId("session-xyz");
        verify(cartItemRepository, never()).deleteByUser(any());
    }
}
