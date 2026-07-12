package com.boutique.vetements.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import com.boutique.maison.config.SecurityConfig;
import com.boutique.maison.controller.CartController;
import com.boutique.maison.model.CartItem;
import com.boutique.maison.model.Product;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.repository.UserRepository;
import com.boutique.maison.service.CartService;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CartController.class)
@Import(SecurityConfig.class)
class CartControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CartService cartService;

    @MockBean
    private UserRepository userRepository;

    @MockBean
    private UserDetailsService userDetailsService;

    private CartItem buildCartItem(BigDecimal price, int qty) {
        Product product = new Product();
        product.setBasePrice(price);

        ProductVariant variant = new ProductVariant();
        variant.setProduct(product);

        CartItem item = new CartItem();
        item.setVariant(variant);
        item.setQuantity(qty);
        return item;
    }

    // ── GET /panier ──────────────────────────────────────────────

    @Test
    void cartPage_isAccessibleAnonymously() throws Exception {
        when(cartService.getCartItems(isNull(), anyString())).thenReturn(List.of());

        mockMvc.perform(get("/panier"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"));
    }

    @Test
    @WithMockUser(username = "user@test.com")
    void cartPage_isAccessibleWhenAuthenticated() throws Exception {
        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.empty());
        when(cartService.getCartItems(isNull(), anyString())).thenReturn(List.of());

        mockMvc.perform(get("/panier"))
                .andExpect(status().isOk())
                .andExpect(view().name("cart"))
                .andExpect(model().attributeExists("cartItems"))
                .andExpect(model().attributeExists("cartTotal"));
    }

    @Test
    void cartPage_computesTotalCorrectly() throws Exception {
        CartItem item = buildCartItem(new BigDecimal("25000"), 2);
        when(cartService.getCartItems(isNull(), anyString())).thenReturn(List.of(item));

        mockMvc.perform(get("/panier"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("cartTotal", new BigDecimal("50000")));
    }

    // ── POST /panier/ajouter ─────────────────────────────────────

    @Test
    void addToCart_redirectsToCart_onSuccess() throws Exception {
        doNothing().when(cartService).addToCart(isNull(), anyString(), eq(1L), eq(2));

        mockMvc.perform(post("/panier/ajouter").with(csrf())
                        .param("variantId", "1")
                        .param("quantite", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/panier"));
    }

    @Test
    void addToCart_usesDefaultQuantityOfOne_whenNotProvided() throws Exception {
        mockMvc.perform(post("/panier/ajouter").with(csrf())
                        .param("variantId", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/panier"));

        verify(cartService).addToCart(isNull(), anyString(), eq(1L), eq(1));
    }

    // ── POST /panier/supprimer/{id} ──────────────────────────────

    @Test
    void removeFromCart_redirectsToCart() throws Exception {
        doNothing().when(cartService).removeFromCart(eq(5L), isNull(), anyString());

        mockMvc.perform(post("/panier/supprimer/5").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/panier"));

        verify(cartService).removeFromCart(eq(5L), isNull(), anyString());
    }
}
