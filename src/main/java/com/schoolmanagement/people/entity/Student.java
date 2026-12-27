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

import java.time.LocalDate;
import java.util.UUID;

/**
 * A {@link com.schoolmanagement.people.entity.Student} is a child enrolled in a
 * {@link com.schoolmanagement.academic.entity.SchoolClass} for an
 * {@link com.schoolmanagement.academic.entity.AcademicYear}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "student",
        uniqueConstraints = @UniqueConstraint(name = "uq_student_user", columnNames = "user_id")
)
@SQLRestriction("deleted_at is null")
public class Student extends AuditableEntity {

    @Column(name = "user_id", unique = true, nullable = true)
    private UUID userId;

    @Column(name = "birthdate")
    private LocalDate birthdate;

    @Column(name = "parent_guardian_id", nullable = true)
    private UUID parentGuardianId;
}
