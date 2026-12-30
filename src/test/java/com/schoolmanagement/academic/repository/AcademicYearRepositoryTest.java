package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class AcademicYearRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private AcademicYearRepository repository;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesAcademicYearAndPopulatesAuditColumns() {
        AcademicYear saved = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getUpdatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();

        Optional<AcademicYear> loaded = repository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("2026-2027");
        assertThat(loaded.get().getStartDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(loaded.get().getEndDate()).isEqualTo(LocalDate.of(2027, 6, 30));
        assertThat(loaded.get().isActive()).isFalse();
    }

    @Test
    void recordsAuthenticatedUserInAuditColumns() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of()));

        AcademicYear saved = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThat(saved.getCreatedBy()).isEqualTo("admin");
        assertThat(saved.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void enforcesUniqueAcademicYearName() {
        repository.saveAndFlush(year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThatThrownBy(() -> repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesOnlyOneActiveAcademicYearAtDatabaseLevel() {
        repository.saveAndFlush(year("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), true));

        assertThatThrownBy(() -> repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesEndDateAfterStartDateAtDatabaseLevel() {
        assertThatThrownBy(() -> repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2027, 6, 30), LocalDate.of(2026, 9, 1), false)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findByActiveTrueReturnsOnlyActiveYear() {
        AcademicYear inactive = repository.saveAndFlush(
                year("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), false));
        AcademicYear active = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        Optional<AcademicYear> found = repository.findByActiveTrue();

        assertThat(found).isPresent();
        assertThat(found.get().getId()).isEqualTo(active.getId());
        assertThat(found.get().getId()).isNotEqualTo(inactive.getId());
    }

    @Test
    void findAllByActiveTrueReturnsAllActiveYears() {
        repository.saveAndFlush(year("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), false));
        AcademicYear active = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        List<AcademicYear> activeYears = repository.findAllByActiveTrue();

        assertThat(activeYears).extracting(AcademicYear::getId).containsExactly(active.getId());
    }

    @Test
    void existsByNameFindsPersistedYear() {
        repository.saveAndFlush(year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThat(repository.existsByName("2026-2027")).isTrue();
        assertThat(repository.existsByName("2030-2031")).isFalse();
    }

    @Test
    void overlapQueryFindsOverlappingDateRange() {
        repository.saveAndFlush(year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2026, 10, 1), LocalDate.of(2027, 5, 1))).isTrue(); // fully inside
        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2026, 8, 1), LocalDate.of(2026, 9, 15))).isTrue(); // overlaps at start
        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2027, 6, 15), LocalDate.of(2027, 8, 1))).isTrue(); // overlaps at end
    }

    @Test
    void overlapQueryDoesNotFindNonOverlappingDateRange() {
        repository.saveAndFlush(year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30))).isFalse(); // ends before start
        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2027, 7, 1), LocalDate.of(2028, 6, 30))).isFalse(); // starts after end
    }

    @Test
    void overlapQueryExcludesSoftDeletedYear() {
        AcademicYear saved = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));
        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2026, 10, 1), LocalDate.of(2027, 5, 1))).isFalse();
    }

    @Test
    void softDeletedYearIsHiddenFromQueries() {
        AcademicYear saved = repository.saveAndFlush(
                year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        // Clear the persistence context so findById hits the database
        // and the @SQLRestriction("deleted_at is null") is applied.
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
        assertThat(repository.findByActiveTrue()).isEmpty();
    }

    private static AcademicYear year(String name, LocalDate startDate, LocalDate endDate, boolean active) {
        return AcademicYear.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .build();
    }
}
