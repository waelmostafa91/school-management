package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.Term;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TermRepository extends JpaRepository<Term, UUID> {

    List<Term> findByAcademicYearIdOrderByOrderAsc(UUID academicYearId);

    Optional<Term> findByNameAndAcademicYearId(String name, UUID academicYearId);

    boolean existsByNameAndAcademicYearId(String name, UUID academicYearId);

    boolean existsByAcademicYearIdAndOrder(UUID academicYearId, Integer order);

    /**
     * Returns true when a non-soft-deleted term exists in the given academic year.
     */
    boolean existsByAcademicYearId(UUID academicYearId);

    /**
     * Returns true when a non-soft-deleted term in the given academic year overlaps the
     * given date range. Two ranges overlap when each starts on or before the other ends.
     */
    boolean existsByAcademicYearIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            UUID academicYearId, LocalDate startDate, LocalDate endDate);

    /**
     * Same as {@link #existsByAcademicYearIdAndEndDateGreaterThanEqualAndStartDateLessThanEqual}
     * but excludes the term with the given id (used on update so a term does not
     * conflict with itself).
     */
    boolean existsByAcademicYearIdAndIdNotAndEndDateGreaterThanEqualAndStartDateLessThanEqual(
            UUID academicYearId, UUID id, LocalDate startDate, LocalDate endDate);
}
