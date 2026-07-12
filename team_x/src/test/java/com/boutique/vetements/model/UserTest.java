package com.boutique.vetements.model;

import org.junit.jupiter.api.Test;

import com.boutique.maison.model.Role;
import com.boutique.maison.model.User;

import static org.assertj.core.api.Assertions.assertThat;

class UserTest {

    @Test
    void getFullName_concatenatesFirstAndLastName() {
        User user = new User();
        user.setFirstName("Jean");
        user.setLastName("Dupont");
        assertThat(user.getFullName()).isEqualTo("Jean Dupont");
    }

    @Test
    void defaultRole_isClient() {
        User user = new User();
        assertThat(user.getRole()).isEqualTo(Role.CLIENT);
    }

    @Test
    void defaultActive_isTrue() {
        User user = new User();
        assertThat(user.isActive()).isTrue();
    }

    @Test
    void settersAndGetters_work() {
        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("hashed");
        user.setFirstName("Alice");
        user.setLastName("Martin");
        user.setRole(Role.ADMIN);
        user.setActive(false);

        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getPasswordHash()).isEqualTo("hashed");
        assertThat(user.getFirstName()).isEqualTo("Alice");
        assertThat(user.getLastName()).isEqualTo("Martin");
        assertThat(user.getRole()).isEqualTo(Role.ADMIN);
        assertThat(user.isActive()).isFalse();
    }

    @Test
    void createdAt_isSetAutomatically() {
        User user = new User();
        assertThat(user.getCreatedAt()).isNotNull();
    }
}
