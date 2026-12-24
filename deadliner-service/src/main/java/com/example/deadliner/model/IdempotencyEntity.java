package com.example.deadliner.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "idempotency")
public class IdempotencyEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "uuid", nullable = false, unique = true, updatable = false)
    private UUID uuid;


    public IdempotencyEntity() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public IdempotencyEntity(UUID eventUUID) {
        this.uuid = eventUUID;
    }
}
