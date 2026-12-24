package com.example.deadliner.repository;

import com.example.deadliner.model.IdempotencyEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface IdempotencyRepository extends JpaRepository<IdempotencyEntity,Long> {
    Optional<IdempotencyEntity> findByUuid(UUID uuid);
}
