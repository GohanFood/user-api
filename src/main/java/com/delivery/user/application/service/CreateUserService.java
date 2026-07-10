package com.delivery.user.application.service;

import com.delivery.user.application.dto.request.CreateUserRequest;
import com.delivery.user.application.dto.response.UserResponse;
import com.delivery.user.application.exception.CpfAlreadyExistsException;
import com.delivery.user.application.exception.EmailAlreadyExistsException;
import com.delivery.user.application.usecase.CreateUserUseCase;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.validation.PasswordValidator;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;
import com.delivery.user.port.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

public class CreateUserService implements CreateUserUseCase {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordValidator passwordValidator;

    public CreateUserService(UserRepository userRepository,
                             PasswordEncoder passwordEncoder,
                             PasswordValidator passwordValidator) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.passwordValidator = passwordValidator;
    }

    @Override
    @Transactional
    public UserResponse execute(CreateUserRequest request) {
        passwordValidator.validate(request.password());

        if (userRepository.existsByEmail(request.email().strip().toLowerCase())) {
            throw new EmailAlreadyExistsException(
                    "Já existe um usuário cadastrado com este e-mail");
        }

        Cpf cpf = new Cpf(request.cpf());
        if (userRepository.existsByCpf(cpf.formatted())) {
            throw new CpfAlreadyExistsException(
                    "Já existe um usuário cadastrado com este CPF");
        }

        String hashedPassword = passwordEncoder.encode(request.password());

        Phone phone = null;
        if (request.phone() != null && !request.phone().isBlank()) {
            phone = Phone.fromRawDigits(request.phone());
        }

        User user = User.builder()
                .name(request.name().strip())
                .email(request.email().strip().toLowerCase())
                .cpf(cpf)
                .passwordHash(hashedPassword)
                .phone(phone)
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);

        return toResponse(saved);
    }

    private UserResponse toResponse(User user) {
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
