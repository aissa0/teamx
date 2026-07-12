package com.boutique.vetements.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.boutique.maison.model.Role;
import com.boutique.maison.model.User;
import com.boutique.maison.repository.UserRepository;
import com.boutique.maison.service.UserService;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void register_savesNewUser_whenEmailNotTaken() {
        when(userRepository.findByEmail("new@test.com")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password")).thenReturn("$2a$encoded");
        when(userRepository.save(any(User.class))).thenAnswer(inv -> inv.getArgument(0));

        User result = userService.register("new@test.com", "password", "Jean", "Dupont");

        assertThat(result.getEmail()).isEqualTo("new@test.com");
        assertThat(result.getPasswordHash()).isEqualTo("$2a$encoded");
        assertThat(result.getFirstName()).isEqualTo("Jean");
        assertThat(result.getLastName()).isEqualTo("Dupont");
        assertThat(result.getRole()).isEqualTo(Role.CLIENT);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_throwsException_whenEmailAlreadyTaken() {
        User existing = new User();
        existing.setEmail("taken@test.com");
        when(userRepository.findByEmail("taken@test.com")).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> userService.register("taken@test.com", "pw", "A", "B"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("email");

        verify(userRepository, never()).save(any());
    }

    @Test
    void register_encodesPassword_beforeSaving() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode("rawPassword")).thenReturn("encoded");
        when(userRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        userService.register("a@b.com", "rawPassword", "A", "B");

        verify(passwordEncoder).encode("rawPassword");
    }

    @Test
    void findByEmail_returnsUser_whenExists() {
        User user = new User();
        user.setEmail("found@test.com");
        when(userRepository.findByEmail("found@test.com")).thenReturn(Optional.of(user));

        Optional<User> result = userService.findByEmail("found@test.com");

        assertThat(result).isPresent();
        assertThat(result.get().getEmail()).isEqualTo("found@test.com");
    }

    @Test
    void findByEmail_returnsEmpty_whenNotFound() {
        when(userRepository.findByEmail("missing@test.com")).thenReturn(Optional.empty());

        Optional<User> result = userService.findByEmail("missing@test.com");

        assertThat(result).isEmpty();
    }
}
