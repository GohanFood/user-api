package com.delivery.user.adapter.out.persistence;

import com.delivery.user.adapter.out.persistence.entity.UserEntity;
import com.delivery.user.adapter.out.persistence.jpa.UserJpaRepository;
import com.delivery.user.adapter.out.persistence.mapper.UserEntityMapper;
import com.delivery.user.domain.user.User;
import com.delivery.user.port.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

public class UserRepositoryJpa implements UserRepository {

    private final UserJpaRepository jpaRepository;
    private final UserEntityMapper mapper;

    public UserRepositoryJpa(UserJpaRepository jpaRepository, UserEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public User save(User user) {
        try {
            UserEntity entity = mapper.toEntity(user);
            UserEntity saved = jpaRepository.save(entity);
            return mapper.toDomain(saved);
        } catch (DataIntegrityViolationException e) {
            String message = e.getMostSpecificCause().getMessage();
            if (message != null && message.contains("users_email_key")) {
                throw new com.delivery.user.application.exception.EmailAlreadyExistsException(
                        "Já existe um usuário cadastrado com este e-mail");
            }
            if (message != null && message.contains("users_cpf_key")) {
                throw new com.delivery.user.application.exception.CpfAlreadyExistsException(
                        "Já existe um usuário cadastrado com este CPF");
            }
            throw e;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return jpaRepository.findById(id)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByCpf(String cpf) {
        return jpaRepository.findByCpf(cpf)
                .map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByCpf(String cpf) {
        return jpaRepository.existsByCpf(cpf);
    }
}
