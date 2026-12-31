package com.schoolmanagement.timetable.entity;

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
 * A single slot in a class timetable: a {@code dayOfWeek} x {@code periodNumber}
 * cell mapped to a scheduled lesson (an existing
 * {@link com.schoolmanagement.teaching.entity.TeacherLessonAssignment}) within
 * an {@link com.schoolmanagement.academic.entity.AcademicYear}.
 * <p>
 * The {@code teacherId} and {@code schoolClassId} are denormalised so timetable
 * views and clash queries can be served without joining the lesson assignment.
 * <p>
 * Soft-delete is used ({@code deleted_at}) so timetable history is preserved;
 * see {@link AuditableEntity#markDeleted()}.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@Entity
@Table(
        name = "timetable_entry",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_timetable_entry_class_slot",
                        columnNames = {"school_class_id", "academic_year_id", "day_of_week", "period_number"}),
                @UniqueConstraint(
                        name = "uq_timetable_entry_teacher_slot",
                        columnNames = {"teacher_id", "academic_year_id", "day_of_week", "period_number"})
        }
)
@SQLRestriction("deleted_at is null")
public class TimetableEntry extends AuditableEntity {

    @Column(name = "school_class_id", nullable = false, updatable = false)
    private UUID schoolClassId;

    @Column(name = "academic_year_id", nullable = false, updatable = false)
    private UUID academicYearId;

    @Column(name = "teacher_lesson_assignment_id", nullable = false, updatable = false)
    private UUID teacherLessonAssignmentId;

    @Column(name = "teacher_id", nullable = false, updatable = false)
    private UUID teacherId;

    @Column(name = "day_of_week", nullable = false)
    private int dayOfWeek;

    @Column(name = "period_number", nullable = false)
    private int periodNumber;
}
