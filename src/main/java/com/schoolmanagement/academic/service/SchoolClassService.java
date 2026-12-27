package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.SchoolClassRequest;
import com.schoolmanagement.academic.dto.SchoolClassResponse;
import com.schoolmanagement.academic.entity.SchoolClass;
import com.schoolmanagement.academic.mapper.SchoolClassMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * School class business logic. A class belongs to exactly one grade level within
 * exactly one academic year and may designate a homeroom teacher.
 * <p>
 * Deleting a class is soft-delete ({@code markDeleted()} + {@code save()}) so
 * enrolment history is preserved (US30: soft delete on academic setup tables).
 * A class cannot be deleted while students are enrolled (RESTRICT); student
 * enrolment is Module 2 (People) and is deferred, so the student-enrolment
 * foreign key to {@code school_class} will enforce RESTRICT at the database
 * level once that module is implemented.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SchoolClassService {

    private final SchoolClassRepository schoolClassRepository;
    private final GradeLevelRepository gradeLevelRepository;
    private final AcademicYearRepository academicYearRepository;
    private final SchoolClassMapper schoolClassMapper;

    @Transactional
    public SchoolClassResponse create(SchoolClassRequest request) {
        validateGradeLevelExists(request.getGradeLevelId());
        validateAcademicYearExists(request.getAcademicYearId());

        if (schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId(
                request.getName(), request.getGradeLevelId(), request.getAcademicYearId())) {
            throw new ConflictException(
                    "Class already exists in this grade level and academic year: " + request.getName());
        }

        SchoolClass entity = schoolClassMapper.toEntity(request);
        SchoolClass saved = schoolClassRepository.save(entity);
        log.info("Created school class {} with id {} in grade level {} and academic year {}",
                saved.getName(), saved.getId(), request.getGradeLevelId(), request.getAcademicYearId());
        return schoolClassMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SchoolClassResponse> findAll() {
        return schoolClassRepository.findAllByOrderByNameAsc()
                .stream()
                .map(schoolClassMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SchoolClassResponse> findAllByGradeLevelId(UUID gradeLevelId) {
        validateGradeLevelExists(gradeLevelId);
        return schoolClassRepository.findByGradeLevelIdOrderByNameAsc(gradeLevelId)
                .stream()
                .map(schoolClassMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SchoolClassResponse> findAllByAcademicYearId(UUID academicYearId) {
        validateAcademicYearExists(academicYearId);
        return schoolClassRepository.findByAcademicYearIdOrderByNameAsc(academicYearId)
                .stream()
                .map(schoolClassMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SchoolClassResponse findById(UUID id) {
        return schoolClassMapper.toResponse(getEntity(id));
    }

    @Transactional
    public SchoolClassResponse update(UUID id, SchoolClassRequest request) {
        SchoolClass schoolClass = getEntity(id);
        validateGradeLevelExists(request.getGradeLevelId());
        validateAcademicYearExists(request.getAcademicYearId());

        boolean identityChanged = !schoolClass.getName().equals(request.getName())
                || !schoolClass.getGradeLevelId().equals(request.getGradeLevelId())
                || !schoolClass.getAcademicYearId().equals(request.getAcademicYearId());
        if (identityChanged
                && schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId(
                        request.getName(), request.getGradeLevelId(), request.getAcademicYearId())) {
            throw new ConflictException(
                    "Class already exists in this grade level and academic year: " + request.getName());
        }

        schoolClass.setName(request.getName());
        schoolClass.setHomeroomTeacherId(request.getHomeroomTeacherId());
        schoolClass.setCapacity(request.getCapacity());

        SchoolClass saved = schoolClassRepository.save(schoolClass);
        log.info("Updated school class {} with id {}", saved.getName(), saved.getId());
        return schoolClassMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        SchoolClass schoolClass = getEntity(id);
        // RESTRICT: a class cannot be deleted while students are enrolled.
        // Student enrolment (Module 2 / People) is deferred, so the
        // student-enrolment FK to school_class will enforce RESTRICT at the
        // database level once that module is implemented.
        // Until then, preserve history per the soft-delete mandate: mark deleted
        // instead of hard-removing the row (US30: soft delete on academic setup
        // tables).
        schoolClass.markDeleted();
        schoolClassRepository.save(schoolClass);
        log.info("Deleted (soft) school class {} with id {}", schoolClass.getName(), schoolClass.getId());
    }

    private SchoolClass getEntity(UUID id) {
        return schoolClassRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("School class not found: " + id));
    }

    private void validateGradeLevelExists(UUID gradeLevelId) {
        if (!gradeLevelRepository.existsById(gradeLevelId)) {
            throw new ResourceNotFoundException("Grade level not found: " + gradeLevelId);
        }
    }

    private void validateAcademicYearExists(UUID academicYearId) {
        if (!academicYearRepository.existsById(academicYearId)) {
            throw new ResourceNotFoundException("Academic year not found: " + academicYearId);
        }
    }
}
