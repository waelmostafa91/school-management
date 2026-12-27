package com.schoolmanagement.people.service;

import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.people.dto.EnrolmentRequest;
import com.schoolmanagement.people.dto.EnrolmentResponse;
import com.schoolmanagement.people.entity.Enrolment;
import com.schoolmanagement.people.mapper.EnrolmentMapper;
import com.schoolmanagement.people.repository.EnrolmentRepository;
import com.schoolmanagement.people.repository.StudentRepository;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class EnrolmentService {

    private final EnrolmentRepository enrolmentRepository;
    private final StudentRepository studentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearRepository academicYearRepository;
    private final GradeLevelRepository gradeLevelRepository;
    private final EnrolmentMapper enrolmentMapper;

    @Transactional
    public EnrolmentResponse create(EnrolmentRequest request) {
        validateStudentExists(request.getStudentId());
        validateClassExists(request.getClassId());
        validateAcademicYearExists(request.getAcademicYearId());

        // Prevent duplicate enrolment
        if (enrolmentRepository.existsByStudentIdAndClassIdAndAcademicYearId(
                request.getStudentId(), request.getClassId(), request.getAcademicYearId())) {
            throw new ConflictException(
                    "Student already enrolled in this class for this academic year");
        }

        // KG1 age validation: student must be 3 years old on October 1
        validateKG1Age(request.getStudentId(), request.getClassId(), request.getAcademicYearId());

        Enrolment entity = enrolmentMapper.toEntity(request);
        entity.setEnrolledAt(request.getEnrolledAt() != null ? request.getEnrolledAt() : LocalDate.now());
        Enrolment saved = enrolmentRepository.save(entity);
        log.info("Created enrolment {} with id {}", saved.getId(), saved.getId());
        return enrolmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<EnrolmentResponse> findAll() {
        return enrolmentRepository.findAll()
                .stream()
                .map(enrolmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public EnrolmentResponse findById(UUID id) {
        return enrolmentMapper.toResponse(getEntity(id));
    }

    @Transactional
    public EnrolmentResponse update(UUID id, EnrolmentRequest request) {
        Enrolment entity = getEntity(id);

        validateStudentExists(request.getStudentId());
        validateClassExists(request.getClassId());
        validateAcademicYearExists(request.getAcademicYearId());

        if (!entity.getStudentId().equals(request.getStudentId())
                || !entity.getClassId().equals(request.getClassId())
                || !entity.getAcademicYearId().equals(request.getAcademicYearId())) {
            if (enrolmentRepository.existsByStudentIdAndClassIdAndAcademicYearId(
                    request.getStudentId(), request.getClassId(), request.getAcademicYearId())) {
                throw new ConflictException(
                        "Student already enrolled in this class for this academic year");
            }
        }

        validateKG1Age(request.getStudentId(), request.getClassId(), request.getAcademicYearId());

        entity.setStudentId(request.getStudentId());
        entity.setClassId(request.getClassId());
        entity.setAcademicYearId(request.getAcademicYearId());
        entity.setEnrolledAt(request.getEnrolledAt());

        Enrolment saved = enrolmentRepository.save(entity);
        log.info("Updated enrolment {} with id {}", saved.getId(), saved.getId());
        return enrolmentMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Enrolment entity = getEntity(id);
        entity.markDeleted();
        enrolmentRepository.save(entity);
        log.info("Deleted (soft) enrolment {} with id {}", entity.getId(), entity.getId());
    }

    private Enrolment getEntity(UUID id) {
        return enrolmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrolment not found: " + id));
    }

    private void validateStudentExists(UUID studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found: " + studentId);
        }
    }

    private void validateClassExists(UUID classId) {
        if (!schoolClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("School class not found: " + classId);
        }
    }

    private void validateAcademicYearExists(UUID academicYearId) {
        if (!academicYearRepository.existsById(academicYearId)) {
            throw new ResourceNotFoundException("Academic year not found: " + academicYearId);
        }
    }

    private void validateKG1Age(UUID studentId, UUID classId, UUID academicYearId) {
        // Load the class to get its grade level
        com.schoolmanagement.academic.entity.SchoolClass schoolClass =
                schoolClassRepository.findById(classId)
                        .orElseThrow(() -> new ResourceNotFoundException("School class not found: " + classId));

        // Load the grade level to check if it's KG1
        com.schoolmanagement.gradelevel.entity.GradeLevel gradeLevel =
                gradeLevelRepository.findById(schoolClass.getGradeLevelId())
                        .orElseThrow(() -> new ResourceNotFoundException("Grade level not found: "
                                + schoolClass.getGradeLevelId()));

        if (!"KG1".equals(gradeLevel.getCode())) {
            return; // Age check only applies to KG1
        }

        // Load the academic year to get the start date
        com.schoolmanagement.academic.entity.AcademicYear academicYear =
                academicYearRepository.findById(academicYearId)
                        .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: "
                                + academicYearId));

        // Load the student to get birthdate
        com.schoolmanagement.people.entity.Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + studentId));

        if (student.getBirthdate() == null) {
            throw new BadRequestException("Student birthdate is required for KG1 enrolment");
        }

        // Student must be 3 years old on October 1 of the academic year's start year
        LocalDate cutoffDate = academicYear.getStartDate()
                .minusYears(3)
                .withMonth(10)
                .withDayOfMonth(1);

        if (student.getBirthdate().isAfter(cutoffDate)) {
            throw new BadRequestException(
                    "Student must be 3 years old on October 1 to enrol in KG1. "
                            + "Birthdate " + student.getBirthdate() + " is after cutoff " + cutoffDate);
        }
    }
}
