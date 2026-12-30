package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID> {

    Optional<AcademicYear> findByActiveTrue();

    List<AcademicYear> findAllByActiveTrue();

    boolean existsByName(String name);

    /**
     * Returns true when a non-soft-deleted academic year already persisted overlaps the
     * given date range. Two ranges overlap when each starts on or before the other ends.
     */
    boolean existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(LocalDate startDate, LocalDate endDate);
}
