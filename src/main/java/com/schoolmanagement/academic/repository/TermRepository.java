package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.Term;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TermRepository extends JpaRepository<Term, UUID> {

    List<Term> findByAcademicYearIdOrderByOrderAsc(UUID academicYearId);

    Optional<Term> findByNameAndAcademicYearId(String name, UUID academicYearId);

    boolean existsByNameAndAcademicYearId(String name, UUID academicYearId);
}
