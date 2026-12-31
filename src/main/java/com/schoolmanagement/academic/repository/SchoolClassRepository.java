package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, UUID> {

    List<SchoolClass> findAllByOrderByNameAsc();

    List<SchoolClass> findByGradeLevelIdOrderByNameAsc(UUID gradeLevelId);

    List<SchoolClass> findByAcademicYearIdOrderByNameAsc(UUID academicYearId);

    Optional<SchoolClass> findByNameAndGradeLevelIdAndAcademicYearId(
            String name, UUID gradeLevelId, UUID academicYearId);

    boolean existsByNameAndGradeLevelIdAndAcademicYearId(
            String name, UUID gradeLevelId, UUID academicYearId);

    /**
     * Returns true when a non-soft-deleted class exists in the given academic year.
     */
    boolean existsByAcademicYearId(UUID academicYearId);

    boolean existsByHomeroomTeacherId(UUID homeroomTeacherId);
}
