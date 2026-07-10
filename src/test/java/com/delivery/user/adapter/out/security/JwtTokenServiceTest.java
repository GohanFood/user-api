package com.delivery.user.adapter.out.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JwtTokenServiceTest {

    private static final String SECRET = "bXlTZWNyZXRLZXlGb3JKd3RUb2tlblNlcnZpY2VUZXN0aW5n";
    private static final long EXPIRATION_HOURS = 24;

    private JwtTokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new JwtTokenService(SECRET, EXPIRATION_HOURS);
    }

    @Test
    void shouldGenerateToken() {
        String token = tokenService.generateToken(1L, "CUSTOMER");
        assertNotNull(token);
        assertFalse(token.isBlank());
    }

    @Test
    void shouldExtractUserIdFromToken() {
        String token = tokenService.generateToken(42L, "CUSTOMER");
        Long userId = tokenService.getUserIdFromToken(token);
        assertEquals(42L, userId);
    }

    @Test
    void shouldExtractRoleFromToken() {
        String token = tokenService.generateToken(1L, "ADMIN");
        String role = tokenService.getRoleFromToken(token);
        assertEquals("admin", role);
    }

    @Test
    void shouldReturnRoleAsLowercase() {
        String token = tokenService.generateToken(1L, "CUSTOMER");
        String role = tokenService.getRoleFromToken(token);
        assertEquals("customer", role);
    }

    @Test
    void shouldValidateValidToken() {
        String token = tokenService.generateToken(1L, "CUSTOMER");
        assertTrue(tokenService.isValidToken(token));
    }

    @Test
    void shouldRejectInvalidToken() {
        assertFalse(tokenService.isValidToken("invalid_token"));
    }

    @Test
    void shouldRejectNullToken() {
        assertFalse(tokenService.isValidToken(null));
    }

    @Test
    void shouldRejectTamperedToken() {
        String token = tokenService.generateToken(1L, "CUSTOMER");
        String tampered = token.substring(0, token.length() - 5) + "XXXXX";
        assertFalse(tokenService.isValidToken(tampered));
    }

    @Test
    void shouldReturnExpirationSeconds() {
        assertEquals(86400L, tokenService.getExpirationSeconds());
    }

    @Test
    void shouldGenerateDifferentTokensForSameUser() {
        String token1 = tokenService.generateToken(1L, "CUSTOMER");
        String token2 = tokenService.generateToken(1L, "CUSTOMER");
        assertNotEquals(token1, token2);
    }
}
