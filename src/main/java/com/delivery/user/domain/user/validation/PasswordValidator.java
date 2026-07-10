package com.delivery.user.domain.user.validation;

import com.delivery.user.domain.user.exception.WeakPasswordException;

public class PasswordValidator {

    private static final int MIN_LENGTH = 8;

    public void validate(String password) {
        if (password == null || password.isBlank()) {
            throw new WeakPasswordException("A senha não pode estar em branco");
        }
        if (password.length() < MIN_LENGTH) {
            throw new WeakPasswordException(
                    "A senha deve ter no mínimo " + MIN_LENGTH + " caracteres");
        }
        if (!password.chars().anyMatch(Character::isUpperCase)) {
            throw new WeakPasswordException(
                    "A senha deve conter pelo menos uma letra maiúscula");
        }
        if (!password.chars().anyMatch(Character::isDigit)) {
            throw new WeakPasswordException(
                    "A senha deve conter pelo menos um número");
        }
        if (password.chars().noneMatch(c -> !Character.isLetterOrDigit(c))) {
            throw new WeakPasswordException(
                    "A senha deve conter pelo menos um caractere especial");
        }
    }
}
