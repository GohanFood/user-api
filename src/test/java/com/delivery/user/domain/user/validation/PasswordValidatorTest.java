package com.delivery.user.domain.user.validation;

import com.delivery.user.domain.user.exception.WeakPasswordException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordValidatorTest {

    private final PasswordValidator validator = new PasswordValidator();

    @Test
    void shouldAcceptValidPassword() {
        assertDoesNotThrow(() -> validator.validate("Str0ng!@#"));
    }

    @Test
    void shouldAcceptPasswordWithMaxLength() {
        assertDoesNotThrow(() -> validator.validate("Abcdef1!abcdef1!abcdef1!abcd"));
    }

    @Test
    void shouldRejectNullPassword() {
        assertThrows(WeakPasswordException.class, () -> validator.validate(null));
    }

    @Test
    void shouldRejectBlankPassword() {
        assertThrows(WeakPasswordException.class, () -> validator.validate(""));
    }

    @Test
    void shouldRejectPasswordShorterThanEightChars() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("Ab1!"));
    }

    @Test
    void shouldRejectPasswordWithoutUppercase() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("str0ng!@#"));
    }

    @Test
    void shouldRejectPasswordWithoutDigit() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("Strong!@#"));
    }

    @Test
    void shouldRejectPasswordWithoutSpecialChar() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("Str0ngPass"));
    }

    @Test
    void shouldRejectPasswordWithOnlyLetters() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("StrongPass"));
    }

    @Test
    void shouldRejectPasswordWithOnlyLettersAndNumbers() {
        assertThrows(WeakPasswordException.class, () -> validator.validate("Str0ngPass"));
    }

    @Test
    void shouldAcceptPasswordWithMultipleSpecialChars() {
        assertDoesNotThrow(() -> validator.validate("Str0ng!@#$%"));
    }

    @Test
    void shouldAcceptPasswordAtExactMinimumLength() {
        assertDoesNotThrow(() -> validator.validate("Abcdef1!"));
    }
}
