package com.khanhd1nh.user.service;

import com.khanhd1nh.user.domain.Role;
import com.khanhd1nh.user.domain.User;
import com.khanhd1nh.user.dto.AuthResponse;
import com.khanhd1nh.user.dto.LoginRequest;
import com.khanhd1nh.user.dto.RegisterRequest;
import com.khanhd1nh.user.repository.RefreshTokenRepository;
import com.khanhd1nh.user.repository.RoleRepository;
import com.khanhd1nh.user.repository.UserRepository;
import com.khanhd1nh.user.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private RoleRepository roleRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, roleRepository, refreshTokenRepository, passwordEncoder, jwtTokenProvider);
    }

    @Test
    void register_Success() {
        RegisterRequest request = new RegisterRequest("user@example.com", "Password123", "Demo User");
        when(userRepository.existsByEmail("user@example.com")).thenReturn(false);
        when(passwordEncoder.encode("Password123")).thenReturn("encodedPassword");
        when(roleRepository.findByName("ROLE_USER")).thenReturn(Optional.of(new Role(UUID.randomUUID(), "ROLE_USER")));

        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtTokenProvider.generateAccessToken(any(), any(), any())).thenReturn("mockAccessToken");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("mockRefreshToken");

        AuthResponse response = authService.register(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("user@example.com");
        assertThat(response.getAccessToken()).isEqualTo("mockAccessToken");
    }

    @Test
    void register_DuplicateEmail_ThrowsException() {
        RegisterRequest request = new RegisterRequest("existing@example.com", "Password123", "Demo User");
        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Email is already registered");
    }

    @Test
    void login_Success() {
        LoginRequest request = new LoginRequest("user@example.com", "Password123");
        User user = new User(UUID.randomUUID(), "user@example.com", "encodedPassword", "Demo User");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Password123", "encodedPassword")).thenReturn(true);
        when(jwtTokenProvider.generateAccessToken(any(), any(), any())).thenReturn("mockAccessToken");
        when(jwtTokenProvider.generateRefreshToken(any())).thenReturn("mockRefreshToken");

        AuthResponse response = authService.login(request);

        assertThat(response).isNotNull();
        assertThat(response.getEmail()).isEqualTo("user@example.com");
        assertThat(response.getAccessToken()).isEqualTo("mockAccessToken");
    }

    @Test
    void login_InvalidPassword_ThrowsException() {
        LoginRequest request = new LoginRequest("user@example.com", "WrongPassword");
        User user = new User(UUID.randomUUID(), "user@example.com", "encodedPassword", "Demo User");

        when(userRepository.findByEmail("user@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("WrongPassword", "encodedPassword")).thenReturn(false);

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Invalid email or password");
    }
}
