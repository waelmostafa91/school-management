package com.schoolmanagement.timetable.repository;

import com.schoolmanagement.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, UUID> {

    boolean existsByTeacherLessonAssignmentId(UUID teacherLessonAssignmentId);
}
