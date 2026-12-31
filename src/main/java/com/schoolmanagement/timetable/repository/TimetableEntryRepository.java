package com.schoolmanagement.timetable.repository;

import com.schoolmanagement.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, UUID> {

    boolean existsByTeacherLessonAssignmentId(UUID teacherLessonAssignmentId);

    /**
     * Returns true when a non-soft-deleted timetable entry already occupies the given
     * class slot (same class, academic year, day and period).
     */
    boolean existsBySchoolClassIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
            UUID schoolClassId, UUID academicYearId, int dayOfWeek, int periodNumber);

    /**
     * Returns true when a non-soft-deleted timetable entry already occupies the given
     * teacher slot (same teacher, academic year, day and period).
     */
    boolean existsByTeacherIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
            UUID teacherId, UUID academicYearId, int dayOfWeek, int periodNumber);

    List<TimetableEntry> findBySchoolClassId(UUID schoolClassId);

    List<TimetableEntry> findBySchoolClassIdAndAcademicYearId(UUID schoolClassId, UUID academicYearId);

    List<TimetableEntry> findByTeacherId(UUID teacherId);

    List<TimetableEntry> findByTeacherIdAndAcademicYearId(UUID teacherId, UUID academicYearId);
}
