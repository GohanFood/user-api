package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.UpdateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.exception.EmailAlreadyExistsException;
import com.delivery.user.application.exception.InvalidCredentialsException;
import com.delivery.user.application.usecase.UpdateUserUseCase;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.exception.UserNotFoundException;
import com.delivery.user.domain.user.validation.PasswordValidator;
import com.delivery.user.domain.user.vo.Phone;
import com.delivery.user.port.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;

public class UpdateUserService implements UpdateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;

    public UpdateUserService(UserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             PasswordValidator passwordValidator) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordValidator = passwordValidator;
    }

    @Override
    public UserResponse execute(Long userId, UpdateUserRequest request) {
        User existing = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        String newName = request.name() != null ? request.name().strip() : existing.name();
        String newEmail = request.email() != null ? request.email().strip().toLowerCase() : existing.email();

        if (request.email() != null && !newEmail.equals(existing.email())) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new EmailAlreadyExistsException(
                        "Já existe um usuário cadastrado com este e-mail");
            }
        }

        Phone newPhone = existing.phone();
        if (request.phone() != null && !request.phone().isBlank()) {
            newPhone = Phone.fromRawDigits(request.phone());
        }

        User updated = User.builder()
                .id(existing.id())
                .name(newName)
                .email(newEmail)
                .cpf(existing.cpf())
                .passwordHash(existing.passwordHash())
                .phone(newPhone)
                .status(existing.status())
                .role(existing.role())
                .lastLoginAt(existing.lastLoginAt())
                .createdAt(existing.createdAt())
                .updatedAt(LocalDateTime.now())
                .deletedAt(existing.deletedAt())
                .build();

        userRepository.save(updated);

        return new UserResponse(
                updated.id(),
                updated.name(),
                updated.email(),
                updated.cpf() != null ? updated.cpf().formatted() : null,
                updated.phone() != null ? updated.phone().formatted() : null,
                null,
                null,
                updated.createdAt(),
                updated.updatedAt(),
                null
        );
    }

    @Override
    public void changePassword(Long userId, String currentPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("Usuário não encontrado"));

        if (!passwordEncoder.matches(currentPassword, user.passwordHash())) {
            throw new InvalidCredentialsException("Senha atual incorreta");
        }

        passwordValidator.validate(newPassword);
        String newHash = passwordEncoder.encode(newPassword);

        User updated = User.builder()
                .id(user.id())
                .name(user.name())
                .email(user.email())
                .cpf(user.cpf())
                .passwordHash(newHash)
                .phone(user.phone())
                .status(user.status())
                .role(user.role())
                .lastLoginAt(user.lastLoginAt())
                .createdAt(user.createdAt())
                .updatedAt(LocalDateTime.now())
                .deletedAt(user.deletedAt())
                .build();

        userRepository.save(updated);
    }
}
