package com.delivery.user.domain.user;

import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserTest {

    @Test
    void shouldCreateUserWithBuilder() {
        Cpf cpf = new Cpf("123.456.789-00");
        Phone phone = new Phone("+5511999999999");

        User user = User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hashed_password")
                .phone(phone)
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        assertNotNull(user);
        assertEquals(1L, user.id());
        assertEquals("Maria Silva", user.name());
        assertEquals("maria@email.com", user.email());
        assertEquals(cpf, user.cpf());
        assertEquals("hashed_password", user.passwordHash());
        assertEquals(phone, user.phone());
        assertEquals(UserStatus.ACTIVE, user.status());
        assertEquals(UserRole.CUSTOMER, user.role());
        assertTrue(user.isActive());
        assertFalse(user.isDeleted());
        assertFalse(user.isAdmin());
    }

    @Test
    void shouldSetDefaultStatusAsActive() {
        Cpf cpf = new Cpf("123.456.789-00");

        User user = User.builder()
                .name("Maria")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hash")
                .build();

        assertEquals(UserStatus.ACTIVE, user.status());
    }

    @Test
    void shouldSetDefaultRoleAsCustomer() {
        Cpf cpf = new Cpf("123.456.789-00");

        User user = User.builder()
                .name("Maria")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hash")
                .build();

        assertEquals(UserRole.CUSTOMER, user.role());
    }

    @Test
    void shouldThrowWhenNameIsBlank() {
        Cpf cpf = new Cpf("123.456.789-00");

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name("")
                        .email("maria@email.com")
                        .cpf(cpf)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenNameIsNull() {
        Cpf cpf = new Cpf("123.456.789-00");

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name(null)
                        .email("maria@email.com")
                        .cpf(cpf)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenNameIsTooShort() {
        Cpf cpf = new Cpf("123.456.789-00");

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name("ab")
                        .email("maria@email.com")
                        .cpf(cpf)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenNameIsTooLong() {
        Cpf cpf = new Cpf("123.456.789-00");
        String longName = "a".repeat(101);

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name(longName)
                        .email("maria@email.com")
                        .cpf(cpf)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenEmailIsBlank() {
        Cpf cpf = new Cpf("123.456.789-00");

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name("Maria")
                        .email("")
                        .cpf(cpf)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenPasswordHashIsBlank() {
        Cpf cpf = new Cpf("123.456.789-00");

        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name("Maria")
                        .email("maria@email.com")
                        .cpf(cpf)
                        .passwordHash("")
                        .build()
        );
    }

    @Test
    void shouldThrowWhenCpfIsNull() {
        assertThrows(IllegalArgumentException.class, () ->
                User.builder()
                        .name("Maria")
                        .email("maria@email.com")
                        .cpf(null)
                        .passwordHash("hash")
                        .build()
        );
    }

    @Test
    void shouldBeDeletedWhenStatusIsDeleted() {
        Cpf cpf = new Cpf("123.456.789-00");

        User user = User.builder()
                .name("Maria")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hash")
                .status(UserStatus.DELETED)
                .build();

        assertTrue(user.isDeleted());
        assertFalse(user.isActive());
    }

    @Test
    void shouldBeAdminWhenRoleIsAdmin() {
        Cpf cpf = new Cpf("123.456.789-00");

        User user = User.builder()
                .name("Maria")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hash")
                .role(UserRole.ADMIN)
                .build();

        assertTrue(user.isAdmin());
    }

    @Test
    void shouldPreserveDeletedAt() {
        Cpf cpf = new Cpf("123.456.789-00");
        LocalDateTime now = LocalDateTime.now();

        User user = User.builder()
                .name("Maria")
                .email("maria@email.com")
                .cpf(cpf)
                .passwordHash("hash")
                .deletedAt(now)
                .build();

        assertEquals(now, user.deletedAt());
    }
}
