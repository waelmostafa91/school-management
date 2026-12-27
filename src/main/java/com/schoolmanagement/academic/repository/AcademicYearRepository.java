package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AcademicYearRepository extends JpaRepository<AcademicYear, UUID> {

    Optional<AcademicYear> findByActiveTrue();

    List<AcademicYear> findAllByActiveTrue();

    boolean existsByName(String name);
}
