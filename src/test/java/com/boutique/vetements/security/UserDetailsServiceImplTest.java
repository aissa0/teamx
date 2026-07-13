package com.boutique.vetements.security;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.boutique.maison.model.Role;
import com.boutique.maison.model.User;
import com.boutique.maison.repository.UserRepository;
import com.boutique.maison.security.UserDetailsServiceImpl;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserDetailsServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserDetailsServiceImpl userDetailsService;

    @Test
    void loadUserByUsername_returnsUserDetails_forClient() {
        User user = new User();
        user.setEmail("client@test.com");
        user.setPasswordHash("$2a$encoded");
        user.setRole(Role.CLIENT);
        when(userRepository.findByEmail("client@test.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("client@test.com");

        assertThat(details.getUsername()).isEqualTo("client@test.com");
        assertThat(details.getPassword()).isEqualTo("$2a$encoded");
        assertThat(details.getAuthorities()).hasSize(1);
        assertThat(details.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_CLIENT");
    }

    @Test
    void loadUserByUsername_returnsAdminAuthority_forAdmin() {
        User user = new User();
        user.setEmail("admin@test.com");
        user.setPasswordHash("$2a$encoded");
        user.setRole(Role.ADMIN);
        when(userRepository.findByEmail("admin@test.com")).thenReturn(Optional.of(user));

        UserDetails details = userDetailsService.loadUserByUsername("admin@test.com");

        assertThat(details.getAuthorities().iterator().next().getAuthority()).isEqualTo("ROLE_ADMIN");
    }

    @Test
    void loadUserByUsername_throwsUsernameNotFoundException_whenUserNotFound() {
        when(userRepository.findByEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userDetailsService.loadUserByUsername("nobody@test.com"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessageContaining("nobody@test.com");
    }
}
