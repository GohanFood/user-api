package com.delivery.user.domain.user;

import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;

import java.time.LocalDateTime;

public class User {

    private final Long id;
    private final String name;
    private final String email;
    private final Cpf cpf;
    private final String passwordHash;
    private final Phone phone;
    private final UserStatus status;
    private final UserRole role;
    private final LocalDateTime lastLoginAt;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime deletedAt;

    private User(Builder builder) {
        this.id = builder.id;
        this.name = builder.name;
        this.email = builder.email;
        this.cpf = builder.cpf;
        this.passwordHash = builder.passwordHash;
        this.phone = builder.phone;
        this.status = builder.status;
        this.role = builder.role;
        this.lastLoginAt = builder.lastLoginAt;
        this.createdAt = builder.createdAt;
        this.updatedAt = builder.updatedAt;
        this.deletedAt = builder.deletedAt;
    }

    public Long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public String email() {
        return email;
    }

    public Cpf cpf() {
        return cpf;
    }

    public String passwordHash() {
        return passwordHash;
    }

    public Phone phone() {
        return phone;
    }

    public UserStatus status() {
        return status;
    }

    public UserRole role() {
        return role;
    }

    public LocalDateTime lastLoginAt() {
        return lastLoginAt;
    }

    public LocalDateTime createdAt() {
        return createdAt;
    }

    public LocalDateTime updatedAt() {
        return updatedAt;
    }

    public LocalDateTime deletedAt() {
        return deletedAt;
    }

    public boolean isActive() {
        return status == UserStatus.ACTIVE;
    }

    public boolean isDeleted() {
        return status == UserStatus.DELETED;
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String name;
        private String email;
        private Cpf cpf;
        private String passwordHash;
        private Phone phone;
        private UserStatus status;
        private UserRole role;
        private LocalDateTime lastLoginAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private LocalDateTime deletedAt;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder name(String name) {
            this.name = name;
            return this;
        }

        public Builder email(String email) {
            this.email = email;
            return this;
        }

        public Builder cpf(Cpf cpf) {
            this.cpf = cpf;
            return this;
        }

        public Builder passwordHash(String passwordHash) {
            this.passwordHash = passwordHash;
            return this;
        }

        public Builder phone(Phone phone) {
            this.phone = phone;
            return this;
        }

        public Builder status(UserStatus status) {
            this.status = status;
            return this;
        }

        public Builder role(UserRole role) {
            this.role = role;
            return this;
        }

        public Builder lastLoginAt(LocalDateTime lastLoginAt) {
            this.lastLoginAt = lastLoginAt;
            return this;
        }

        public Builder createdAt(LocalDateTime createdAt) {
            this.createdAt = createdAt;
            return this;
        }

        public Builder updatedAt(LocalDateTime updatedAt) {
            this.updatedAt = updatedAt;
            return this;
        }

        public Builder deletedAt(LocalDateTime deletedAt) {
            this.deletedAt = deletedAt;
            return this;
        }

        public User build() {
            if (name == null || name.isBlank()) {
                throw new IllegalArgumentException("Nome não pode estar em branco");
            }
            if (name.length() < 3 || name.length() > 100) {
                throw new IllegalArgumentException(
                        "Nome deve ter entre 3 e 100 caracteres");
            }
            if (email == null || email.isBlank()) {
                throw new IllegalArgumentException("Email não pode estar em branco");
            }
            if (passwordHash == null || passwordHash.isBlank()) {
                throw new IllegalArgumentException("Hash de senha não pode estar em branco");
            }
            if (cpf == null) {
                throw new IllegalArgumentException("CPF é obrigatório");
            }
            if (status == null) {
                this.status = UserStatus.ACTIVE;
            }
            if (role == null) {
                this.role = UserRole.CUSTOMER;
            }
            return new User(this);
        }
    }
}
