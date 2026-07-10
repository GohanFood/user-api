package com.delivery.user.config;

import com.delivery.user.adapter.out.persistence.UserRepositoryJpa;
import com.delivery.user.adapter.out.persistence.jpa.IdempotencyKeyJpaRepository;
import com.delivery.user.adapter.out.persistence.jpa.UserJpaRepository;
import com.delivery.user.adapter.out.persistence.mapper.UserEntityMapper;
import com.delivery.user.application.service.AuthService;
import com.delivery.user.application.service.CreateUserService;
import com.delivery.user.application.service.DeleteUserService;
import com.delivery.user.application.service.GetUserService;
import com.delivery.user.application.service.UpdateUserService;
import com.delivery.user.application.usecase.AuthenticateUserUseCase;
import com.delivery.user.application.usecase.CreateUserUseCase;
import com.delivery.user.application.usecase.DeleteUserUseCase;
import com.delivery.user.application.usecase.GetUserUseCase;
import com.delivery.user.application.usecase.UpdateUserUseCase;
import com.delivery.user.domain.user.validation.PasswordValidator;
import com.delivery.user.port.TokenService;
import com.delivery.user.port.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BeanConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public PasswordValidator passwordValidator() {
        return new PasswordValidator();
    }

    @Bean
    public UserEntityMapper userEntityMapper() {
        return new UserEntityMapper();
    }

    @Bean
    public UserRepository userRepository(UserJpaRepository jpaRepository,
                                         UserEntityMapper mapper) {
        return new UserRepositoryJpa(jpaRepository, mapper);
    }

    @Bean
    public CreateUserUseCase createUserUseCase(UserRepository userRepository,
                                               PasswordEncoder passwordEncoder,
                                               PasswordValidator passwordValidator) {
        return new CreateUserService(userRepository, passwordEncoder, passwordValidator);
    }

    @Bean
    public GetUserUseCase getUserUseCase(UserRepository userRepository) {
        return new GetUserService(userRepository);
    }

    @Bean
    public UpdateUserUseCase updateUserUseCase(UserRepository userRepository,
                                               PasswordEncoder passwordEncoder,
                                               PasswordValidator passwordValidator) {
        return new UpdateUserService(userRepository, passwordEncoder, passwordValidator);
    }

    @Bean
    public DeleteUserUseCase deleteUserUseCase(UserRepository userRepository) {
        return new DeleteUserService(userRepository);
    }

    @Bean
    public AuthenticateUserUseCase authenticateUserUseCase(UserRepository userRepository,
                                                           PasswordEncoder passwordEncoder,
                                                           TokenService tokenService) {
        return new AuthService(userRepository, passwordEncoder, tokenService);
    }
}
