package com.schoolmanagement.people.repository;

import com.schoolmanagement.people.entity.ParentGuardian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParentGuardianRepository extends JpaRepository<ParentGuardian, UUID> {

    Optional<ParentGuardian> findByUserId(UUID userId);

    boolean existsByUserId(UUID userId);
}
