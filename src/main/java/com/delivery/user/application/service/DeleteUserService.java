package com.delivery.user.application.service;

import com.delivery.user.application.usecase.DeleteUserUseCase;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.port.UserRepository;

import java.time.LocalDateTime;

public class DeleteUserService implements DeleteUserUseCase {

    private final UserRepository userRepository;

    public DeleteUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void execute(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        User deleted = User.builder()
                .id(user.id())
                .name(user.name())
                .email(user.email())
                .cpf(user.cpf())
                .passwordHash(user.passwordHash())
                .phone(user.phone())
                .status(UserStatus.DELETED)
                .role(user.role())
                .lastLoginAt(user.lastLoginAt())
                .createdAt(user.createdAt())
                .updatedAt(LocalDateTime.now())
                .deletedAt(LocalDateTime.now())
                .build();

        userRepository.save(deleted);
    }
}
