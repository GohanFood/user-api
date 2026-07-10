package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.CreateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.exception.CpfAlreadyExistsException;
import com.delivery.user.application.exception.EmailAlreadyExistsException;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.exception.WeakPasswordException;
import com.delivery.user.domain.user.validation.PasswordValidator;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.port.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CreateUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PasswordValidator passwordValidator;

    @InjectMocks
    private CreateUserService createUserService;

    @Test
    void shouldCreateUserSuccessfully() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria Silva", "maria@email.com", "123.456.789-00",
                "Str0ng!@#", "11999999999");

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByCpf(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_hash");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return User.builder()
                    .id(1L)
                    .name(user.name())
                    .email(user.email())
                    .cpf(user.cpf())
                    .passwordHash(user.passwordHash())
                    .phone(user.phone())
                    .status(user.status())
                    .role(user.role())
                    .createdAt(LocalDateTime.now())
                    .build();
        });

        UserResponse response = createUserService.execute(request);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Maria Silva", response.name());
        assertEquals("maria@email.com", response.email());
        assertEquals("123.456.789-00", response.cpf());
        assertEquals("+5511999999999", response.phone());
        assertNotNull(response.createdAt());
        assertNull(response.updatedAt());

        verify(passwordValidator).validate("Str0ng!@#");
        verify(userRepository).existsByEmail("maria@email.com");
        verify(userRepository).existsByCpf("123.456.789-00");
        verify(userRepository).save(any());
    }

    @Test
    void shouldCreateUserWithoutPhone() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria Silva", "maria@email.com", "123.456.789-00",
                "Str0ng!@#", null);

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByCpf(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("encoded_hash");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return User.builder()
                    .id(1L)
                    .name(user.name())
                    .email(user.email())
                    .cpf(user.cpf())
                    .passwordHash(user.passwordHash())
                    .phone(null)
                    .status(user.status())
                    .role(user.role())
                    .createdAt(LocalDateTime.now())
                    .build();
        });

        UserResponse response = createUserService.execute(request);

        assertNull(response.phone());
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria", "maria@email.com", "123.456.789-00",
                "Str0ng!@#", null);

        when(userRepository.existsByEmail("maria@email.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> createUserService.execute(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCpfAlreadyExists() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria", "maria@email.com", "123.456.789-00",
                "Str0ng!@#", null);

        when(userRepository.existsByEmail(any())).thenReturn(false);
        when(userRepository.existsByCpf("123.456.789-00")).thenReturn(true);

        assertThrows(CpfAlreadyExistsException.class,
                () -> createUserService.execute(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenPasswordIsWeak() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria", "maria@email.com", "123.456.789-00",
                "123", null);

        doThrow(new WeakPasswordException("Senha fraca"))
                .when(passwordValidator).validate("123");

        assertThrows(WeakPasswordException.class,
                () -> createUserService.execute(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldNormalizeEmailToLowercase() {
        CreateUserRequest request = new CreateUserRequest(
                "Maria", "MARIA@EMAIL.COM", "123.456.789-00",
                "Str0ng!@#", null);

        when(userRepository.existsByEmail("maria@email.com")).thenReturn(false);
        when(userRepository.existsByCpf(any())).thenReturn(false);
        when(passwordEncoder.encode(any())).thenReturn("hash");
        when(userRepository.save(any())).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            return User.builder()
                    .id(1L)
                    .name(user.name())
                    .email(user.email())
                    .cpf(user.cpf())
                    .passwordHash(user.passwordHash())
                    .status(user.status())
                    .role(user.role())
                    .createdAt(LocalDateTime.now())
                    .build();
        });

        UserResponse response = createUserService.execute(request);

        assertEquals("maria@email.com", response.email());
    }
}
