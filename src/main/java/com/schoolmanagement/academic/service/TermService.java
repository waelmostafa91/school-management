package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.TermRequest;
import com.schoolmanagement.academic.dto.TermResponse;
import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.entity.Term;
import com.schoolmanagement.academic.mapper.TermMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.TermRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/**
 * Term business logic. A term belongs to exactly one academic year.
 * <ul>
 *   <li>A term's dates fall within its academic year's dates.</li>
 *   <li>Terms within the same academic year do not overlap in dates.</li>
 *   <li>Each term has a unique, sequential {@code order} starting at 1 within its academic year.</li>
 *   <li>Term names are unique within an academic year.</li>
 *   <li>The number and names of terms are configurable per year (no fixed limit on {@code order}).</li>
 * </ul>
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TermService {

    private final TermRepository termRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TermMapper termMapper;

    @Transactional
    public TermResponse create(UUID academicYearId, TermRequest request) {
        validateDateRange(request);
        AcademicYear year = getAcademicYear(academicYearId);
        validateDatesWithinYear(request, year);
        validateOrder(academicYearId, request.getOrder(), null);

        if (termRepository.existsByNameAndAcademicYearId(request.getName(), academicYearId)) {
            throw new ConflictException("Term already exists in this academic year: " + request.getName());
        }
        if (termRepository.existsByAcademicYearIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
                academicYearId, request.getStartDate(), request.getEndDate())) {
            throw new BadRequestException("Term dates overlap with an existing term in this academic year");
        }

        Term entity = termMapper.toEntity(request);
        entity.setAcademicYearId(academicYearId);
        Term saved = termRepository.save(entity);
        log.info("Created term {} with id {} in academic year {}", saved.getName(), saved.getId(), academicYearId);
        return termMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TermResponse> findAllByAcademicYearId(UUID academicYearId) {
        return termRepository.findByAcademicYearIdOrderByOrderAsc(academicYearId)
                .stream()
                .map(termMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TermResponse findById(UUID id) {
        return termMapper.toResponse(getEntity(id));
    }

    @Transactional
    public TermResponse update(UUID id, TermRequest request) {
        Term term = getEntity(id);
        AcademicYear year = getAcademicYear(term.getAcademicYearId());
        validateDateRange(request);
        validateDatesWithinYear(request, year);
        validateOrder(term.getAcademicYearId(), request.getOrder(), term);

        if (!term.getName().equals(request.getName())
                && termRepository.existsByNameAndAcademicYearId(request.getName(), term.getAcademicYearId())) {
            throw new ConflictException("Term already exists in this academic year: " + request.getName());
        }
        if (termRepository.existsByAcademicYearIdAndIdNotAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
                term.getAcademicYearId(), id, request.getStartDate(), request.getEndDate())) {
            throw new BadRequestException("Term dates overlap with an existing term in this academic year");
        }

        term.setName(request.getName());
        term.setStartDate(request.getStartDate());
        term.setEndDate(request.getEndDate());
        term.setOrder(request.getOrder());

        Term saved = termRepository.save(term);
        log.info("Updated term {} with id {}", saved.getName(), saved.getId());
        return termMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Term term = getEntity(id);
        // RESTRICT: a term cannot be deleted while exams or attendance depend on it.
        // Exam/attendance modules (Modules 5/6) are deferred, so their FKs to term
        // will enforce RESTRICT at the database level once implemented.
        // Until then, preserve history per the soft-delete mandate: mark deleted
        // instead of hard-removing the row (US11: "historical data is preserved").
        term.markDeleted();
        termRepository.save(term);
        log.info("Deleted (soft) term {} with id {}", term.getName(), term.getId());
    }

    private Term getEntity(UUID id) {
        return termRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Term not found: " + id));
    }

    private AcademicYear getAcademicYear(UUID academicYearId) {
        return academicYearRepository.findById(academicYearId)
                .orElseThrow(() -> new ResourceNotFoundException("Academic year not found: " + academicYearId));
    }

    private void validateDateRange(TermRequest request) {
        if (request.getStartDate() != null
                && request.getEndDate() != null
                && !request.getEndDate().isAfter(request.getStartDate())) {
            throw new BadRequestException("End date must be after start date");
        }
    }

    private void validateDatesWithinYear(TermRequest request, AcademicYear year) {
        if (request.getStartDate().isBefore(year.getStartDate())
                || request.getEndDate().isAfter(year.getEndDate())) {
            throw new BadRequestException("Term dates must fall within academic year "
                    + year.getName() + " (" + year.getStartDate() + " to " + year.getEndDate() + ")");
        }
    }

    /**
     * Validates the term {@code order} business rules within an academic year:
     * <ul>
     *   <li>order must be at least 1</li>
     *   <li>order must be unique within the academic year</li>
     *   <li>when creating or changing a term's order, orders must be sequential starting at 1</li>
     * </ul>
     */
    private void validateOrder(UUID academicYearId, Integer order, Term current) {
        if (order == null || order < 1) {
            throw new BadRequestException("Order must be at least 1");
        }

        boolean isNew = current == null;
        boolean changing = !isNew && current.getOrder() != order;

        if ((isNew || changing)
                && termRepository.existsByAcademicYearIdAndOrder(academicYearId, order)) {
            throw new ConflictException("Term order already exists in this academic year: " + order);
        }

        if (isNew || changing) {
            Integer maxOrder = termRepository.findByAcademicYearIdOrderByOrderAsc(academicYearId).stream()
                    .map(Term::getOrder)
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            int expected = maxOrder == 0 ? 1 : maxOrder + 1;
            if (order != expected) {
                throw new BadRequestException("Term orders must be sequential, starting at 1");
            }
        }
    }
}
