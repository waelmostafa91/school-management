package com.schoolmanagement.people.repository;

import com.schoolmanagement.people.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);

    List<Student> findByParentGuardianId(UUID parentGuardianId);

    boolean existsByParentGuardianId(UUID parentGuardianId);
}
