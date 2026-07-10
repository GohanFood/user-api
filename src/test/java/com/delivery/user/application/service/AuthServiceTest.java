package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.LoginRequest;
import com.delivery.user.application.dto.response.AuthResponse;
import com.delivery.user.application.exception.InvalidCredentialsException;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.port.TokenService;
import com.delivery.user.port.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @InjectMocks
    private AuthService authService;

    private User createActiveUser() {
        return User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("encoded_hash")
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldAuthenticateSuccessfully() {
        LoginRequest request = new LoginRequest("maria@email.com", "Str0ng!@#");
        User user = createActiveUser();

        when(userRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Str0ng!@#", "encoded_hash")).thenReturn(true);
        when(tokenService.generateToken(1L, "CUSTOMER")).thenReturn("jwt_token");
        when(tokenService.getExpirationSeconds()).thenReturn(86400L);
        when(userRepository.save(any())).thenReturn(user);

        AuthResponse response = authService.execute(request);

        assertNotNull(response);
        assertEquals("jwt_token", response.token());
        assertEquals(86400L, response.expiresIn());
        assertNotNull(response.lastLoginAt());
        assertEquals(1L, response.user().id());
        assertEquals("Maria Silva", response.user().name());
        assertEquals("maria@email.com", response.user().email());

        verify(userRepository).save(any());
    }

    @Test
    void shouldThrowWhenEmailNotFound() {
        LoginRequest request = new LoginRequest("naoexiste@email.com", "Str0ng!@#");

        when(userRepository.findByEmail("naoexiste@email.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.execute(request));
    }

    @Test
    void shouldThrowWhenPasswordIsIncorrect() {
        LoginRequest request = new LoginRequest("maria@email.com", "wrong_password");
        User user = createActiveUser();

        when(userRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong_password", "encoded_hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.execute(request));
    }

    @Test
    void shouldThrowWhenUserIsDeleted() {
        LoginRequest request = new LoginRequest("maria@email.com", "Str0ng!@#");
        User deletedUser = User.builder()
                .id(1L)
                .name("Maria")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("encoded_hash")
                .status(UserStatus.DELETED)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(deletedUser));

        assertThrows(InvalidCredentialsException.class,
                () -> authService.execute(request));
    }

    @Test
    void shouldNormalizeEmailToLowercase() {
        LoginRequest request = new LoginRequest("MARIA@EMAIL.COM", "Str0ng!@#");
        User user = createActiveUser();

        when(userRepository.findByEmail("maria@email.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("Str0ng!@#", "encoded_hash")).thenReturn(true);
        when(tokenService.generateToken(1L, "CUSTOMER")).thenReturn("token");
        when(tokenService.getExpirationSeconds()).thenReturn(86400L);
        when(userRepository.save(any())).thenReturn(user);

        AuthResponse response = authService.execute(request);

        assertNotNull(response);
    }
}
