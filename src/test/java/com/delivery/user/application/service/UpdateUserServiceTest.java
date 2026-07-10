package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.UpdateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.exception.EmailAlreadyExistsException;
import com.delivery.user.application.exception.InvalidCredentialsException;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.domain.user.validation.PasswordValidator;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;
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
class UpdateUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PasswordValidator passwordValidator;

    @InjectMocks
    private UpdateUserService updateUserService;

    private User createUser() {
        return User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("encoded_hash")
                .phone(new Phone("+5511999999999"))
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldUpdateNameAndPhone() {
        User existing = createUser();
        UpdateUserRequest request = new UpdateUserRequest("Maria Souza", null, "11988888888");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = updateUserService.execute(1L, request);

        assertEquals("Maria Souza", response.name());
        assertEquals("+5511988888888", response.phone());
        assertEquals("maria@email.com", response.email());
    }

    @Test
    void shouldUpdateEmail() {
        User existing = createUser();
        UpdateUserRequest request = new UpdateUserRequest(null, "novo@email.com", null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("novo@email.com")).thenReturn(false);
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        UserResponse response = updateUserService.execute(1L, request);

        assertEquals("novo@email.com", response.email());
    }

    @Test
    void shouldThrowWhenEmailAlreadyExists() {
        User existing = createUser();
        UpdateUserRequest request = new UpdateUserRequest(null, "existente@email.com", null);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("existente@email.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> updateUserService.execute(1L, request));
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        UpdateUserRequest request = new UpdateUserRequest("Novo Nome", null, null);

        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> updateUserService.execute(99L, request));
    }

    @Test
    void shouldChangePasswordSuccessfully() {
        User existing = createUser();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("oldPass1!", "encoded_hash")).thenReturn(true);
        doNothing().when(passwordValidator).validate("NewStr0ng!");
        when(passwordEncoder.encode("NewStr0ng!")).thenReturn("new_encoded_hash");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        assertDoesNotThrow(() ->
                updateUserService.changePassword(1L, "oldPass1!", "NewStr0ng!"));
    }

    @Test
    void shouldThrowWhenCurrentPasswordIsWrong() {
        User existing = createUser();

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(passwordEncoder.matches("wrong", "encoded_hash")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> updateUserService.changePassword(1L, "wrong", "NewStr0ng!"));
    }

    @Test
    void shouldThrowWhenUserNotFoundForPasswordChange() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> updateUserService.changePassword(99L, "old", "new"));
    }
}
