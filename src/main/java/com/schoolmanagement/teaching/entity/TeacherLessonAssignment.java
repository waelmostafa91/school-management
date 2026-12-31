package com.schoolmanagement.teaching.entity;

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
 * The link that assigns a {@link Teacher} to teach a {@link Subject} to a specific
 * {@link com.schoolmanagement.academic.entity.SchoolClass} for an {@link
 * com.schoolmanagement.academic.entity.AcademicYear}.
 */
@Entity
@Table(
        name = "teacher_lesson_assignment",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_teacher_lesson_assignment",
                columnNames = {"teacher_id", "subject_id", "school_class_id", "academic_year_id"}
        )
)
@SQLRestriction("deleted_at is null")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class TeacherLessonAssignment extends AuditableEntity {

    @Column(name = "teacher_id", nullable = false, updatable = false)
    private UUID teacherId;

    @Column(name = "subject_id", nullable = false, updatable = false)
    private UUID subjectId;

    @Column(name = "school_class_id", nullable = false, updatable = false)
    private UUID schoolClassId;

    @Column(name = "academic_year_id", nullable = false, updatable = false)
    private UUID academicYearId;
}
