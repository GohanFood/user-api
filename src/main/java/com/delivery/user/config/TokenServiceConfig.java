package com.delivery.user.config;

import com.delivery.user.adapter.out.security.JwtTokenService;
import com.delivery.user.port.TokenService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TokenServiceConfig {

    private final JwtConfig jwtConfig;

    public TokenServiceConfig(JwtConfig jwtConfig) {
        this.jwtConfig = jwtConfig;
    }

    @Bean
    public TokenService tokenService() {
        return new JwtTokenService(jwtConfig.getSecret(), jwtConfig.getExpirationHours());
    }
}
