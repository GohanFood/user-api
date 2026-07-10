package com.delivery.user.application.service;

import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.usecase.GetUserUseCase;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.port.UserRepository;

public class GetUserService implements GetUserUseCase {

    private final UserRepository userRepository;

    public GetUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserResponse findById(Long id, boolean isAdmin) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        if (isAdmin) {
            return toAdminResponse(user);
        }
        return toResponse(user);
    }

    @Override
    public UserResponse findMe(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));
        return toResponse(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.id(),
                user.name(),
                user.email(),
                user.cpf() != null ? user.cpf().formatted() : null,
                user.phone() != null ? user.phone().formatted() : null,
                null,
                null,
                user.createdAt(),
                user.updatedAt(),
                null
        );
    }

    private UserResponse toAdminResponse(User user) {
        return new UserResponse(
                user.id(),
                user.name(),
                user.email(),
                user.cpf() != null ? user.cpf().formatted() : null,
                user.phone() != null ? user.phone().formatted() : null,
                user.status().name().toLowerCase(),
                user.role().name().toLowerCase(),
                user.createdAt(),
                user.updatedAt(),
                user.deletedAt()
        );
    }
}
