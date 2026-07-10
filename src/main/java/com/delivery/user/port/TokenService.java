package com.delivery.user.port;

public interface TokenService {
    String generateToken(Long userId, String role);
    Long getUserIdFromToken(String token);
    String getRoleFromToken(String token);
    boolean isValidToken(String token);
    long getExpirationSeconds();
}
