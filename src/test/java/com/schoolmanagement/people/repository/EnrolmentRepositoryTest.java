package com.schoolmanagement.people.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.entity.SchoolClass;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.people.entity.Enrolment;
import com.schoolmanagement.people.entity.Student;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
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
class EnrolmentRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private EnrolmentRepository repository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SchoolClassRepository schoolClassRepository;

    @Autowired
    private AcademicYearRepository academicYearRepository;

    @Autowired
    private GradeLevelRepository gradeLevelRepository;

    @Autowired
    private EntityManager entityManager;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void savesEnrolmentAndPopulatesAuditColumns() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(
                gradeLevel("TX1", "Test Grade 1", 10));
        SchoolClass schoolClass = schoolClassRepository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));
        Student student = studentRepository.saveAndFlush(
                student(UUID.randomUUID(), null, null));

        Enrolment saved = repository.saveAndFlush(
                enrolment(UUID.randomUUID(), student.getId(), schoolClass.getId(), year.getId(), LocalDate.of(2026, 9, 1)));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStudentId()).isEqualTo(student.getId());
        assertThat(saved.getClassId()).isEqualTo(schoolClass.getId());
        assertThat(saved.getAcademicYearId()).isEqualTo(year.getId());
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();
    }

    @Test
    void enforcesUniqueEnrolmentPerStudentClassYear() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(
                gradeLevel("TX1", "Test Grade 1", 10));
        SchoolClass schoolClass = schoolClassRepository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));
        Student student = studentRepository.saveAndFlush(
                student(UUID.randomUUID(), null, null));
        repository.saveAndFlush(enrolment(UUID.randomUUID(), student.getId(), schoolClass.getId(), year.getId(), LocalDate.of(2026, 9, 1)));

        assertThatThrownBy(() -> repository.saveAndFlush(
                enrolment(UUID.randomUUID(), student.getId(), schoolClass.getId(), year.getId(), LocalDate.of(2026, 9, 2))))
                .isInstanceOf(org.springframework.dao.DataIntegrityViolationException.class);
    }

    @Test
    void softDeletedEnrolmentIsHiddenFromQueries() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(
                gradeLevel("TX1", "Test Grade 1", 10));
        SchoolClass schoolClass = schoolClassRepository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));
        Student student = studentRepository.saveAndFlush(
                student(UUID.randomUUID(), null, null));
        Enrolment saved = repository.saveAndFlush(
                enrolment(UUID.randomUUID(), student.getId(), schoolClass.getId(), year.getId(), LocalDate.of(2026, 9, 1)));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    void findByClassIdReturnsEnrolmentsForThatClass() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(
                gradeLevel("TX1", "Test Grade 1", 10));
        SchoolClass schoolClass = schoolClassRepository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));
        Student student = studentRepository.saveAndFlush(
                student(UUID.randomUUID(), null, null));
        repository.saveAndFlush(enrolment(UUID.randomUUID(), student.getId(), schoolClass.getId(), year.getId(), LocalDate.of(2026, 9, 1)));

        List<Enrolment> enrolments = repository.findByClassId(schoolClass.getId());

        assertThat(enrolments).hasSize(1);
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

    private static SchoolClass schoolClass(String name, UUID gradeLevelId, UUID yearId, int capacity) {
        return SchoolClass.builder()
                .name(name)
                .gradeLevelId(gradeLevelId)
                .academicYearId(yearId)
                .capacity(capacity)
                .build();
    }

    private static Student student(UUID id, UUID userId, UUID parentGuardianId) {
        return Student.builder()
                .id(id)
                .userId(userId)
                .parentGuardianId(parentGuardianId)
                .build();
    }

    private static Enrolment enrolment(UUID id, UUID studentId, UUID classId, UUID yearId, LocalDate enrolledAt) {
        return Enrolment.builder()
                .id(id)
                .studentId(studentId)
                .classId(classId)
                .academicYearId(yearId)
                .enrolledAt(enrolledAt)
                .build();
    }
}
