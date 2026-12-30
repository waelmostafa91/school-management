package com.schoolmanagement.academic.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.entity.SchoolClass;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.people.entity.Teacher;
import com.schoolmanagement.people.repository.TeacherRepository;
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
class SchoolClassRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private SchoolClassRepository repository;

    @Autowired
    private GradeLevelRepository gradeLevelRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Autowired
    private TeacherRepository teacherRepository;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesClassAndPopulatesAuditColumns() {
        GradeLevel gradeLevel = gradeLevel("TX1", "Test Grade 1", 10);
        GradeLevel savedGradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel);
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        SchoolClass saved = repository.saveAndFlush(
                schoolClass("Grade 1-A", savedGradeLevel.getId(), year.getId(), 30));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getGradeLevelId()).isEqualTo(savedGradeLevel.getId());
        assertThat(saved.getAcademicYearId()).isEqualTo(year.getId());
        assertThat(saved.getName()).isEqualTo("Grade 1-A");
        assertThat(saved.getCapacity()).isEqualTo(30);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getUpdatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();

        Optional<SchoolClass> loaded = repository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getName()).isEqualTo("Grade 1-A");
    }

    @Test
    void recordsAuthenticatedUserInAuditColumns() {
        GradeLevel savedGradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear savedYear = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of()));

        SchoolClass saved = repository.saveAndFlush(
                schoolClass("Grade 1-A", savedGradeLevel.getId(), savedYear.getId(), 30));

        assertThat(saved.getCreatedBy()).isEqualTo("admin");
        assertThat(saved.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void enforcesClassBelongsToExistingGradeLevel() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThatThrownBy(() -> repository.saveAndFlush(
                schoolClass("Grade 1-A", UUID.randomUUID(), year.getId(), 30)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesClassBelongsToExistingAcademicYear() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));

        assertThatThrownBy(() -> repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), UUID.randomUUID(), 30)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueClassNameWithinGradeLevelAndYear() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        repository.saveAndFlush(schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));

        assertThatThrownBy(() -> repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 35)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesHomeroomTeacherForeignKeyRestrict() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        // Nonexistent teacher id: DB FK RESTRICT must reject the insert.
        assertThatThrownBy(() -> repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), UUID.randomUUID(), 30)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void savesClassWithHomeroomTeacherWhenTeacherExists() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        Teacher teacher = teacherRepository.saveAndFlush(teacher("T1"));

        SchoolClass saved = repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), teacher.getId(), 30));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getHomeroomTeacherId()).isEqualTo(teacher.getId());
    }

    @Test
    void enforcesCapacityCheck() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        assertThatThrownBy(() -> repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 0)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void findByGradeLevelIdOrderByNameAscReturnsClassesForThatGradeLevelOnly() {
        GradeLevel gradeLevelA = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        GradeLevel gradeLevelB = gradeLevelRepository.saveAndFlush(gradeLevel("TX2", "Test Grade 2", 11));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));

        repository.saveAndFlush(schoolClass("Grade 1-B", gradeLevelA.getId(), year.getId(), 25));
        repository.saveAndFlush(schoolClass("Grade 1-A", gradeLevelA.getId(), year.getId(), 30));
        repository.saveAndFlush(schoolClass("Grade 2-A", gradeLevelB.getId(), year.getId(), 28));

        List<SchoolClass> classesForGradeA = repository.findByGradeLevelIdOrderByNameAsc(gradeLevelA.getId());

        assertThat(classesForGradeA).hasSize(2);
        assertThat(classesForGradeA).extracting(SchoolClass::getName).containsExactly("Grade 1-A", "Grade 1-B");
    }

    @Test
    void findByAcademicYearIdOrderByNameAscReturnsClassesForThatYearOnly() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear yearA = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        AcademicYear yearB = academicYearRepository.saveAndFlush(
                academicYear("2027-2028", LocalDate.of(2027, 9, 1), LocalDate.of(2028, 6, 30), false));

        repository.saveAndFlush(schoolClass("Grade 1-B", gradeLevel.getId(), yearA.getId(), 25));
        repository.saveAndFlush(schoolClass("Grade 1-A", gradeLevel.getId(), yearA.getId(), 30));
        repository.saveAndFlush(schoolClass("Grade 1-A", gradeLevel.getId(), yearB.getId(), 30));

        List<SchoolClass> classesForYearA = repository.findByAcademicYearIdOrderByNameAsc(yearA.getId());

        assertThat(classesForYearA).hasSize(2);
        assertThat(classesForYearA).extracting(SchoolClass::getName).containsExactly("Grade 1-A", "Grade 1-B");
    }

    @Test
    void softDeletedClassIsHiddenFromQueries() {
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(gradeLevel("TX1", "Test Grade 1", 10));
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        SchoolClass saved = repository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));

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

    private static GradeLevel gradeLevel(String code, String name, int level) {
        return GradeLevel.builder()
                .code(code)
                .name(name)
                .level(level)
                .build();
    }

    private static Teacher teacher(String employeeId) {
        return Teacher.builder()
                .employeeId(employeeId)
                .build();
    }

    private static SchoolClass schoolClass(String name, UUID gradeLevelId, UUID academicYearId, int capacity) {
        return schoolClass(name, gradeLevelId, academicYearId, null, capacity);
    }

    private static SchoolClass schoolClass(String name, UUID gradeLevelId, UUID academicYearId,
                                           UUID homeroomTeacherId, int capacity) {
        return SchoolClass.builder()
                .name(name)
                .gradeLevelId(gradeLevelId)
                .academicYearId(academicYearId)
                .homeroomTeacherId(homeroomTeacherId)
                .capacity(capacity)
                .build();
    }
}
