package com.khanhd1nh.user.service;

import com.khanhd1nh.common.api.ErrorResponse;
import com.khanhd1nh.user.domain.RefreshToken;
import com.khanhd1nh.user.domain.Role;
import com.khanhd1nh.user.domain.User;
import com.khanhd1nh.user.dto.AuthResponse;
import com.khanhd1nh.user.dto.LoginRequest;
import com.khanhd1nh.user.dto.RefreshTokenRequest;
import com.khanhd1nh.user.dto.RegisterRequest;
import com.khanhd1nh.user.repository.RefreshTokenRepository;
import com.khanhd1nh.user.repository.RoleRepository;
import com.khanhd1nh.user.repository.UserRepository;
import com.khanhd1nh.user.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public AuthService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenProvider jwtTokenProvider) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email is already registered");
        }

        User user = new User();
        user.setId(UUID.randomUUID());
        user.setEmail(request.getEmail());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setFullName(request.getFullName());

        Role userRole = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> roleRepository.save(new Role(UUID.randomUUID(), "ROLE_USER")));
        user.getRoles().add(userRole);

        User savedUser = userRepository.save(user);
        return createAuthTokenResponse(savedUser);
    }

    @Transactional
    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return createAuthTokenResponse(user);
    }

    @Transactional
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String tokenStr = request.getRefreshToken();
        String userIdStr = jwtTokenProvider.getUserIdFromToken(tokenStr);
        UUID userId = UUID.fromString(userIdStr);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return createAuthTokenResponse(user);
    }

    private AuthResponse createAuthTokenResponse(User user) {
        Set<String> roleNames = user.getRoles().stream()
                .map(Role::getName)
                .collect(Collectors.toSet());

        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getEmail(), roleNames);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user.getId());

        // Save RefreshToken
        RefreshToken tokenEntity = new RefreshToken();
        tokenEntity.setId(UUID.randomUUID());
        tokenEntity.setUserId(user.getId());
        tokenEntity.setTokenHash(refreshToken);
        tokenEntity.setExpiresAt(Instant.now().plusSeconds(604800)); // 7 days
        refreshTokenRepository.save(tokenEntity);

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getFullName(),
                accessToken,
                refreshToken,
                roleNames
        );
    }
}
