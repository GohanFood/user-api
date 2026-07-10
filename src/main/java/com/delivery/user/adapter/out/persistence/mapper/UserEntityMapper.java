package com.delivery.user.adapter.out.persistence.mapper;

import com.delivery.user.adapter.out.persistence.entity.UserEntity;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;

public class UserEntityMapper {

    public UserEntity toEntity(User domain) {
        UserEntity entity = new UserEntity();
        entity.setId(domain.id());
        entity.setName(domain.name());
        entity.setEmail(domain.email());
        entity.setCpf(domain.cpf() != null ? domain.cpf().formatted() : null);
        entity.setPasswordHash(domain.passwordHash());
        entity.setPhone(domain.phone() != null ? domain.phone().formatted() : null);
        entity.setStatus(domain.status().name().toLowerCase());
        entity.setRole(domain.role().name().toLowerCase());
        entity.setLastLoginAt(domain.lastLoginAt());
        entity.setCreatedAt(domain.createdAt());
        entity.setUpdatedAt(domain.updatedAt());
        entity.setDeletedAt(domain.deletedAt());
        return entity;
    }

    public User toDomain(UserEntity entity) {
        return User.builder()
                .id(entity.getId())
                .name(entity.getName())
                .email(entity.getEmail())
                .cpf(entity.getCpf() != null ? new Cpf(entity.getCpf()) : null)
                .passwordHash(entity.getPasswordHash())
                .phone(entity.getPhone() != null ? new Phone(entity.getPhone()) : null)
                .status(UserStatus.valueOf(entity.getStatus().toUpperCase()))
                .role(UserRole.valueOf(entity.getRole().toUpperCase()))
                .lastLoginAt(entity.getLastLoginAt())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .deletedAt(entity.getDeletedAt())
                .build();
    }
}
