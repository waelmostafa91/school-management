package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.Term;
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
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class TermRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private TermRepository repository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesTermAndPopulatesAuditColumns() {
        AcademicYear year = academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        AcademicYear savedYear = academicYearRepository.saveAndFlush(year);

        Term saved = repository.saveAndFlush(
                term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, savedYear.getId()));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getAcademicYearId()).isEqualTo(savedYear.getId());
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getUpdatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();

        Optional<Term> loaded = repository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("Term 1");
        assertThat(loaded.get().getOrder()).isEqualTo(1);
    }

    @Test
    void recordsAuthenticatedUserInAuditColumns() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of()));

        Term saved = repository.saveAndFlush(
                term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, year.getId()));

        assertThat(saved.getCreatedBy()).isEqualTo("admin");
        assertThat(saved.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void enforcesTermBelongsToExistingAcademicYear() {
        assertThatThrownBy(() -> repository.saveAndFlush(
                term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, UUID.randomUUID())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueTermNameWithinYear() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        repository.saveAndFlush(term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, year.getId()));

        assertThatThrownBy(() -> repository.saveAndFlush(
                term("Term 1", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31), 2, year.getId())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void allowsOrderBeyondThreeBecauseTermsAreConfigurablePerYear() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        Term saved = repository.saveAndFlush(
                term("Term 4", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 4, year.getId()));

        assertThat(saved.getOrder()).isEqualTo(4);
    }

    @Test
    void enforcesUniqueTermOrderWithinYear() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        repository.saveAndFlush(term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, year.getId()));

        assertThatThrownBy(() -> repository.saveAndFlush(
                term("Term 2", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31), 1, year.getId())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesEndDateAfterStartDateCheck() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThatThrownBy(() -> repository.saveAndFlush(
                term("Term 1", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 9, 1), 1, year.getId())))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findByAcademicYearIdOrderByOrderAscReturnsTermsForThatYearOnly() {
        AcademicYear yearA = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        AcademicYear yearB = academicYearRepository.saveAndFlush(
                academicYear("2027-2028", LocalDate.of(2027, 9, 1), LocalDate.of(2028, 6, 30), false));

        repository.saveAndFlush(term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearA.getId()));
        repository.saveAndFlush(term("Term 2", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31), 2, yearA.getId()));
        repository.saveAndFlush(term("Term 1", LocalDate.of(2027, 9, 1), LocalDate.of(2027, 12, 15), 1, yearB.getId()));

        List<Term> termsForYearA = repository.findByAcademicYearIdOrderByOrderAsc(yearA.getId());

        assertThat(termsForYearA).hasSize(2);
        assertThat(termsForYearA).extracting(Term::getName).containsExactly("Term 1", "Term 2");
        assertThat(termsForYearA).extracting(Term::getOrder).containsExactly(1, 2);
    }

    @Test
    void softDeletedTermIsHiddenFromQueries() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        Term saved = repository.saveAndFlush(
                term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, year.getId()));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    private static AcademicYear academicYear(String name, LocalDate startDate, LocalDate endDate, boolean active) {
        return AcademicYear.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .build();
    }

    private static Term term(String name, LocalDate startDate, LocalDate endDate, int order, UUID academicYearId) {
        return Term.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .order(order)
                .academicYearId(academicYearId)
                .build();
    }
}
