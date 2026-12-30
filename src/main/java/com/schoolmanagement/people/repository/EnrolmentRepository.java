package com.schoolmanagement.people.repository;

import com.schoolmanagement.people.entity.Enrolment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrolmentRepository extends JpaRepository<Enrolment, UUID> {

    List<Enrolment> findByStudentId(UUID studentId);

    List<Enrolment> findByClassId(UUID classId);

    boolean existsByClassId(UUID classId);

    List<Enrolment> findByAcademicYearId(UUID academicYearId);

    Optional<Enrolment> findByStudentIdAndClassIdAndAcademicYearId(
            UUID studentId, UUID classId, UUID academicYearId);

    boolean existsByStudentIdAndClassIdAndAcademicYearId(
            UUID studentId, UUID classId, UUID academicYearId);

    boolean existsByStudentId(UUID studentId);
}
