package com.delivery.user.adapter.out.persistence;

import com.delivery.user.adapter.out.persistence.entity.UserEntity;
import com.delivery.user.adapter.out.persistence.mapper.UserEntityMapper;
import com.delivery.user.domain.user.User;
import com.delivery.user.domain.user.UserRole;
import com.delivery.user.domain.user.UserStatus;
import com.delivery.user.domain.user.vo.Cpf;
import com.delivery.user.domain.user.vo.Phone;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class UserEntityMapperTest {

    private final UserEntityMapper mapper = new UserEntityMapper();

    @Test
    void shouldMapDomainToEntity() {
        User domain = User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("encoded_hash")
                .phone(new Phone("+5511999999999"))
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.of(2026, 7, 9, 17, 0))
                .build();

        UserEntity entity = mapper.toEntity(domain);

        assertEquals(1L, entity.getId());
        assertEquals("Maria Silva", entity.getName());
        assertEquals("maria@email.com", entity.getEmail());
        assertEquals("123.456.789-00", entity.getCpf());
        assertEquals("encoded_hash", entity.getPasswordHash());
        assertEquals("+5511999999999", entity.getPhone());
        assertEquals("active", entity.getStatus());
        assertEquals("customer", entity.getRole());
    }

    @Test
    void shouldMapEntityToDomain() {
        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setName("Maria Silva");
        entity.setEmail("maria@email.com");
        entity.setCpf("123.456.789-00");
        entity.setPasswordHash("encoded_hash");
        entity.setPhone("+5511999999999");
        entity.setStatus("active");
        entity.setRole("customer");
        entity.setCreatedAt(LocalDateTime.of(2026, 7, 9, 17, 0));

        User domain = mapper.toDomain(entity);

        assertEquals(1L, domain.id());
        assertEquals("Maria Silva", domain.name());
        assertEquals("maria@email.com", domain.email());
        assertEquals("123.456.789-00", domain.cpf().formatted());
        assertEquals("encoded_hash", domain.passwordHash());
        assertEquals("+5511999999999", domain.phone().formatted());
        assertEquals(UserStatus.ACTIVE, domain.status());
        assertEquals(UserRole.CUSTOMER, domain.role());
    }

    @Test
    void shouldMapDomainWithoutPhone() {
        User domain = User.builder()
                .id(1L)
                .name("Maria")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("hash")
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .createdAt(LocalDateTime.now())
                .build();

        UserEntity entity = mapper.toEntity(domain);

        assertNull(entity.getPhone());
    }

    @Test
    void shouldMapEntityWithoutPhone() {
        UserEntity entity = new UserEntity();
        entity.setId(1L);
        entity.setName("Maria");
        entity.setEmail("maria@email.com");
        entity.setCpf("123.456.789-00");
        entity.setPasswordHash("hash");
        entity.setStatus("active");
        entity.setRole("customer");
        entity.setCreatedAt(LocalDateTime.now());

        User domain = mapper.toDomain(entity);

        assertNull(domain.phone());
    }

    @Test
    void shouldRoundtripCorrectly() {
        User original = User.builder()
                .id(1L)
                .name("Maria Silva")
                .email("maria@email.com")
                .cpf(new Cpf("123.456.789-00"))
                .passwordHash("encoded_hash")
                .phone(new Phone("+5511999999999"))
                .status(UserStatus.ACTIVE)
                .role(UserRole.CUSTOMER)
                .lastLoginAt(LocalDateTime.of(2026, 7, 10, 12, 0))
                .createdAt(LocalDateTime.of(2026, 7, 9, 17, 0))
                .updatedAt(LocalDateTime.of(2026, 7, 10, 10, 0))
                .deletedAt(null)
                .build();

        UserEntity entity = mapper.toEntity(original);
        User recovered = mapper.toDomain(entity);

        assertEquals(original.id(), recovered.id());
        assertEquals(original.name(), recovered.name());
        assertEquals(original.email(), recovered.email());
        assertEquals(original.cpf(), recovered.cpf());
        assertEquals(original.passwordHash(), recovered.passwordHash());
        assertEquals(original.phone(), recovered.phone());
        assertEquals(original.status(), recovered.status());
        assertEquals(original.role(), recovered.role());
        assertEquals(original.lastLoginAt(), recovered.lastLoginAt());
        assertEquals(original.createdAt(), recovered.createdAt());
        assertEquals(original.updatedAt(), recovered.updatedAt());
        assertEquals(original.deletedAt(), recovered.deletedAt());
    }
}
