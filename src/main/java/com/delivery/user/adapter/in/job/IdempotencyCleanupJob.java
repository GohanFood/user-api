package com.delivery.user.adapter.in.job;

import com.delivery.user.adapter.out.persistence.jpa.IdempotencyKeyJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

import java.time.LocalDateTime;

public class IdempotencyCleanupJob {

    private static final Logger log = LoggerFactory.getLogger(IdempotencyCleanupJob.class);
    private static final long TTL_HOURS = 1;

    private final IdempotencyKeyJpaRepository repository;

    public IdempotencyCleanupJob(IdempotencyKeyJpaRepository repository) {
        this.repository = repository;
    }

    @Scheduled(fixedRate = 300000)
    public void cleanup() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(TTL_HOURS);
        repository.deleteByCreatedAtBefore(cutoff);
        log.debug("Limpeza de chaves de idempotência concluída");
    }
}
