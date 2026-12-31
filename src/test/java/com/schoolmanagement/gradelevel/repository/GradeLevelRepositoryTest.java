package com.schoolmanagement.gradelevel.repository;

import com.schoolmanagement.gradelevel.entity.GradeLevel;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class GradeLevelRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private GradeLevelRepository repository;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesGradeLevelAndPopulatesAuditColumns() {
        GradeLevel saved = repository.saveAndFlush(
                level("T1", "Test 1", 1));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getUpdatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();

        Optional<GradeLevel> loaded = repository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getCode()).isEqualTo("T1");
        assertThat(loaded.get().getName()).isEqualTo("Test 1");
        assertThat(loaded.get().getLevel()).isEqualTo(1);
    }

    @Test
    void recordsAuthenticatedUserInAuditColumns() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of()));

        GradeLevel saved = repository.saveAndFlush(
                level("T1", "Test 1", 1));

        assertThat(saved.getCreatedBy()).isEqualTo("admin");
        assertThat(saved.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void enforcesUniqueGradeLevelCode() {
        repository.saveAndFlush(level("T1", "Test 1", 1));

        assertThatThrownBy(() -> repository.saveAndFlush(
                level("T1", "Test 1", 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findAllByOrderByLevelAscReturnsOrderedGradeLevels() {
        repository.saveAndFlush(level("T1", "Test 1", 10));
        repository.saveAndFlush(level("T2", "Test 2", 11));
        repository.saveAndFlush(level("T3", "Test 3", 12));

        List<GradeLevel> all = repository.findAllByOrderByLevelAsc();

        assertThat(all).extracting(GradeLevel::getCode)
                .containsSequence("T1", "T2", "T3");
    }

    @Test
    void findByCodeFindsPersistedGradeLevel() {
        repository.saveAndFlush(level("T1", "Test 1", 1));

        assertThat(repository.findByCode("T1")).isPresent();
        assertThat(repository.findByCode("G9")).isEmpty();
    }

    @Test
    void existsByLevelFindsPersistedGradeLevel() {
        repository.saveAndFlush(level("T1", "Test 1", 9));

        assertThat(repository.existsByLevel(9)).isTrue();
        assertThat(repository.existsByLevel(10)).isFalse();
    }

    @Test
    void existsByCodeFindsPersistedGradeLevel() {
        repository.saveAndFlush(level("T1", "Test 1", 1));

        assertThat(repository.existsByCode("T1")).isTrue();
        assertThat(repository.existsByCode("G9")).isFalse();
    }

    @Test
    void softDeletedGradeLevelIsHiddenFromQueries() {
        GradeLevel saved = repository.saveAndFlush(level("T1", "Test 1", 10));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAllByOrderByLevelAsc())
                .extracting(GradeLevel::getCode)
                .doesNotContain("T1");
    }

    private static GradeLevel level(String code, String name, int level) {
        return GradeLevel.builder()
                .code(code)
                .name(name)
                .level(level)
                .build();
    }
}
