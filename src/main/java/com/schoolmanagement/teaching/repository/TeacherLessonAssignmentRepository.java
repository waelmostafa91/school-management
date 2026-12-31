package com.schoolmanagement.teaching.repository;

import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TeacherLessonAssignmentRepository extends JpaRepository<TeacherLessonAssignment, UUID> {

    boolean existsByTeacherIdAndSubjectIdAndSchoolClassIdAndAcademicYearId(
            UUID teacherId, UUID subjectId, UUID schoolClassId, UUID academicYearId);
}
