package com.schoolmanagement.gradelevel.repository;

import com.schoolmanagement.gradelevel.entity.GradeLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GradeLevelRepository extends JpaRepository<GradeLevel, UUID> {

    Optional<GradeLevel> findByCode(String code);

    boolean existsByCode(String code);

    boolean existsByLevel(Integer level);

    List<GradeLevel> findAllByOrderByLevelAsc();
}
