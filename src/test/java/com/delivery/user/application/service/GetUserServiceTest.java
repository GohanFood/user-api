package com.delivery.user.application.service;

import com.delivery.user.application.dto.response.UserResponse;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GetUserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private GetUserService getUserService;

    private User createUser() {
        return User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("hash")
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();
    }

    @Test
    void shouldFindUserByIdForAdmin() {
        User user = createUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = getUserService.findById(1L, true);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("active", response.status());
        assertEquals("customer", response.role());
    }

    @Test
    void shouldFindMe() {
        User user = createUser();
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponse response = getUserService.findMe(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("Maria Silva", response.name());
        assertNull(response.status());
        assertNull(response.role());
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> getUserService.findById(99L, true));
    }

    @Test
    void shouldThrowWhenMeNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class,
                () -> getUserService.findMe(99L));
    }
}
