package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.CartItem;
import com.boutique.maison.model.ProductVariant;
import com.boutique.maison.model.User;

import static org.assertj.core.api.Assertions.assertThat;

class CartItemTest {

    @Test
    void settersAndGetters_work() {
        User user = new User();
        user.setEmail("user@test.com");

        ProductVariant variant = new ProductVariant();
        variant.setSku("SKU-001");

        CartItem item = new CartItem();
        item.setUser(user);
        item.setSessionId("session-abc");
        item.setVariant(variant);
        item.setQuantity(3);

        assertThat(item.getUser()).isSameAs(user);
        assertThat(item.getSessionId()).isEqualTo("session-abc");
        assertThat(item.getVariant()).isSameAs(variant);
        assertThat(item.getQuantity()).isEqualTo(3);
    }

    @Test
    void anonymousCartItem_hasNoUser() {
        CartItem item = new CartItem();
        item.setSessionId("anon-session");
        item.setQuantity(1);
        assertThat(item.getUser()).isNull();
        assertThat(item.getSessionId()).isEqualTo("anon-session");
    }
}
