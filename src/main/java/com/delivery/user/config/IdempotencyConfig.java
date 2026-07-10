package com.delivery.user.config;

import com.delivery.user.adapter.in.job.IdempotencyCleanupJob;
import com.delivery.user.adapter.out.persistence.jpa.IdempotencyKeyJpaRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class IdempotencyConfig {

    @Bean
    public IdempotencyCleanupJob idempotencyCleanupJob(IdempotencyKeyJpaRepository repository) {
        return new IdempotencyCleanupJob(repository);
    }
}
