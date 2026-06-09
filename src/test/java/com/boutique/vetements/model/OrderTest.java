package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.Order;
import com.boutique.maison.model.OrderStatus;
import com.boutique.maison.model.User;

import java.math.BigDecimal;
import static org.assertj.core.api.Assertions.assertThat;

class OrderTest {

    @Test
    void defaultStatus_isPending() {
        Order order = new Order();
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PENDING);
    }

    @Test
    void settersAndGetters_work() {
        User user = new User();
        user.setEmail("client@test.com");

        Order order = new Order();
        order.setUser(user);
        order.setStatus(OrderStatus.PAID);
        order.setTotalAmount(new BigDecimal("150000"));
        order.setShippingAddress("Beyrouth, Liban");

        assertThat(order.getUser()).isSameAs(user);
        assertThat(order.getStatus()).isEqualTo(OrderStatus.PAID);
        assertThat(order.getTotalAmount()).isEqualByComparingTo("150000");
        assertThat(order.getShippingAddress()).isEqualTo("Beyrouth, Liban");
    }

    @Test
    void timestamps_areSetAutomatically() {
        Order order = new Order();
        assertThat(order.getCreatedAt()).isNotNull();
        assertThat(order.getUpdatedAt()).isNotNull();
    }

    @Test
    void orderStatusValues_allExist() {
        assertThat(OrderStatus.values()).containsExactlyInAnyOrder(
                OrderStatus.PENDING, OrderStatus.PAID, OrderStatus.SHIPPED,
                OrderStatus.DELIVERED, OrderStatus.CANCELLED);
    }
}
