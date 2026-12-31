package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.AcademicYearRequest;
import com.schoolmanagement.academic.dto.AcademicYearResponse;
import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.mapper.AcademicYearMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.academic.repository.TermRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AcademicYearService {

    private final AcademicYearRepository academicYearRepository;
    private final TermRepository termRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearMapper academicYearMapper;

    @Transactional
    public AcademicYearResponse create(AcademicYearRequest request) {
        validateDateRange(request);
        if (academicYearRepository.existsByName(request.getName())) {
            throw new ConflictException("Academic year already exists: " + request.getName());
        }
        if (academicYearRepository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                request.getStartDate(), request.getEndDate())) {
            throw new BadRequestException("Date range overlaps with an existing academic year");
        }

        AcademicYear entity = academicYearMapper.toEntity(request);
        entity.setActive(false);
        AcademicYear saved = academicYearRepository.save(entity);
        log.info("Created academic year {} with id {}", saved.getName(), saved.getId());
        return academicYearMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<AcademicYearResponse> findAll() {
        return academicYearRepository.findAll(Sort.by(Sort.Direction.DESC, "startDate"))
                .stream()
                .map(academicYearMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public AcademicYearResponse findById(UUID id) {
        return academicYearMapper.toResponse(getEntity(id));
    }

    @Transactional(readOnly = true)
    public AcademicYearResponse findActive() {
        AcademicYear activeYear = academicYearRepository.findByActiveTrue()
                .orElseThrow(() -> new ResourceNotFoundException("No active academic year found"));
        return academicYearMapper.toResponse(activeYear);
    }

    /**
     * Marks the given academic year as active and deactivates every other
     * active year in the same transaction.
     */
    @Transactional
    public AcademicYearResponse activate(UUID id) {
        AcademicYear target = getEntity(id);

        List<AcademicYear> activeYears = academicYearRepository.findAllByActiveTrue();
        for (AcademicYear year : activeYears) {
            if (!year.getId().equals(target.getId())) {
                year.setActive(false);
            }
        }
        // Flush deactivations before activating the target so the partial unique
        // index on is_active never sees two active rows.
        academicYearRepository.flush();

        target.setActive(true);
        AcademicYear saved = academicYearRepository.save(target);
        log.info("Activated academic year {} with id {}", saved.getName(), saved.getId());
        return academicYearMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        AcademicYear year = getEntity(id);
        // RESTRICT: an academic year cannot be deleted while terms or classes
        // depend on it. Historical data is preserved via soft-delete.
        if (termRepository.existsByAcademicYearId(id)) {
            throw new ConflictException(
                    "Cannot delete academic year " + year.getName() + " because terms exist for it");
        }
        if (schoolClassRepository.existsByAcademicYearId(id)) {
            throw new ConflictException(
                    "Cannot delete academic year " + year.getName() + " because classes exist for it");
        }
        year.markDeleted();
        academicYearRepository.save(year);
        log.info("Deleted (soft) academic year {} with id {}", year.getName(), year.getId());
    }

    private AcademicYear getEntity(UUID id) {
        return academicYearRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: " + id));
    }

    private void validateDateRange(AcademicYearRequest request) {
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && !request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }
    }
}
