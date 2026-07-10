package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.LoginRequest;
import com.delivery.user.application.dto.response.AuthResponse;
import com.delivery.user.application.exception.InvalidCredentialsException;
import com.delivery.user.application.usecase.AuthenticateUserUseCase;
import com.delivery.user.domain.user.User;
import com.delivery.user.port.TokenService;
import com.delivery.user.port.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

public class AuthService implements AuthenticateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       TokenService tokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    @Override
    public AuthResponse execute(LoginRequest request) {
        User user = userRepository.findByEmail(request.email().strip().toLowerCase())
                .orElseThrow(() -> new InvalidCredentialsException("E-mail ou senha incorretos"));

        if (user.isDeleted()) {
            throw new InvalidCredentialsException("Conta deletada");
        }

        if (!passwordEncoder.matches(request.password(), user.passwordHash())) {
            throw new InvalidCredentialsException("E-mail ou senha incorretos");
        }

        String token = tokenService.generateToken(user.id(), user.role().name());
        LocalDateTime now = LocalDateTime.now();

        User updatedUser = User.builder()
                .id(user.id())
                .name(user.name())
                .email(user.email())
                .cpf(user.cpf())
                .passwordHash(user.passwordHash())
                .phone(user.phone())
                .status(user.status())
                .role(user.role())
                .lastLoginAt(now)
                .createdAt(user.createdAt())
                .updatedAt(user.updatedAt())
                .deletedAt(user.deletedAt())
                .build();

        userRepository.save(updatedUser);

        return new AuthResponse(
                token,
                tokenService.getExpirationSeconds(),
                now,
                new AuthResponse.AuthUser(user.id(), user.name(), user.email())
        );
    }
}
