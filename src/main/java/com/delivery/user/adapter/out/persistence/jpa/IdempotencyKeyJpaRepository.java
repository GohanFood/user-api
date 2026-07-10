package com.delivery.user.adapter.out.persistence.jpa;

import com.delivery.user.adapter.out.persistence.entity.IdempotencyKeyEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface IdempotencyKeyJpaRepository extends JpaRepository<IdempotencyKeyEntity, Long> {
    Optional<IdempotencyKeyEntity> findByKey(String key);
    void deleteByCreatedAtBefore(LocalDateTime cutoff);
}
