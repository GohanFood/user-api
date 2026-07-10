package com.delivery.user.application.service;

import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.port.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class DeleteUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private DeleteUserService deleteUserService;

    @Test
    void shouldSoftDeleteUser() {
        User user = User.builder()
                .id(1L)
                .name("Maria")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("hash")
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        deleteUserService.execute(1L);

        verify(userRepository).save(argThat(savedUser ->
                savedUser.status() == UserStatus.DELETED
                        && savedUser.deletedAt() != null
        ));
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> deleteUserService.execute(99L));
    }
}
