package com.schoolmanagement.academic.entity;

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
 * A school class (for example {@code Grade 1-A}) within a specific
 * {@link com.schoolmanagement.academic.entity.GradeLevel} and
 * {@link com.schoolmanagement.academic.entity.AcademicYear}. A class belongs to
 * exactly one grade level within exactly one academic year and may designate a
 * homeroom {@link com.schoolmanagement.common.entity.AuditableEntity}.
 * <p>
 * Soft-delete is used ({@code deleted_at}) so enrolment history is preserved;
 * see {@link #markDeleted()}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "school_class",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_school_class_grade_year_name",
                columnNames = {"grade_level_id", "academic_year_id", "name"})
)
@SQLRestriction("deleted_at is null")
public class SchoolClass extends AuditableEntity {

    @Column(name = "grade_level_id", nullable = false, updatable = false)
    private UUID gradeLevelId;

    @Column(name = "academic_year_id", nullable = false, updatable = false)
    private UUID academicYearId;

    @Column(name = "homeroom_teacher_id", nullable = true)
    private UUID homeroomTeacherId;

    @Column(name = "name", nullable = false, length = 50)
    private String name;

    @Column(name = "capacity", nullable = false)
    private int capacity;
}
