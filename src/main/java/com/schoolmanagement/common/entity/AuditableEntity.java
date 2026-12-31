package com.schoolmanagement.common.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.UUID;

/**
 * Base class for all persistent domain entities.
 * <p>
 * Provides an application-generated UUID primary key, audit columns
 * ({@code created_at}, {@code updated_at}, {@code created_by}, {@code updated_by})
 * and the soft-delete marker {@code deleted_at}. Audit columns are populated by
 * {@link AuditEntityListener} on persist and update.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@MappedSuperclass
@EntityListeners(AuditEntityListener.class)
public abstract class AuditableEntity {

    @Id
    @Builder.Default
    @Column(name = "id", nullable = false, updatable = false)
    protected UUID id = UUID.randomUUID();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "created_by", nullable = false, updatable = false, length = 100)
    private String createdBy;

    @Column(name = "updated_by", nullable = false, length = 100)
    private String updatedBy;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    /**
     * Marks the entity as soft-deleted. Soft-deleted entities are hidden from
     * queries by the entity's {@code @SQLRestriction}.
     */
    public void markDeleted() {
        this.deletedAt = Instant.now();
    }
}
