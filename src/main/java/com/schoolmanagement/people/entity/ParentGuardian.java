package com.schoolmanagement.people.entity;

import com.schoolmanagement.common.entity.AuditableEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.SQLRestriction;

import java.util.UUID;

/**
 * A {@link com.schoolmanagement.people.entity.ParentGuardian} is a person
 * legally responsible for one or more {@link com.schoolmanagement.people.entity.Student}s.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "parent_guardian",
        uniqueConstraints = @UniqueConstraint(name = "uq_parent_guardian_user", columnNames = "user_id")
)
@SQLRestriction("deleted_at is null")
public class ParentGuardian extends AuditableEntity {

    @Column(name = "user_id", unique = true, nullable = true)
    private UUID userId;

    @Column(name = "phone", length = 50)
    private String phone;

    @Column(name = "email", length = 255)
    private String email;

    @Column(name = "relationship", length = 50)
    private String relationship;
}
