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
 * An {@link com.schoolmanagement.people.entity.Enrolment} records that a
 * {@link com.schoolmanagement.people.entity.Student} is enrolled in a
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
        name = "enrolment",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_enrolment_student_class_year",
                columnNames = {"student_id", "class_id", "academic_year_id"}
        )
)
@SQLRestriction("deleted_at is null")
public class Enrolment extends AuditableEntity {

    @Column(name = "student_id", nullable = false, updatable = false)
    private UUID studentId;

    @Column(name = "class_id", nullable = false, updatable = false)
    private UUID classId;

    @Column(name = "academic_year_id", nullable = false, updatable = false)
    private UUID academicYearId;

    @Column(name = "enrolled_at", nullable = false)
    private LocalDate enrolledAt;
}
