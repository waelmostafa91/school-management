package com.schoolmanagement.timetable.repository;

import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.entity.SchoolClass;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.people.entity.Teacher;
import com.schoolmanagement.people.repository.TeacherRepository;
import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import com.schoolmanagement.teaching.repository.TeacherLessonAssignmentRepository;
import com.schoolmanagement.timetable.entity.TimetableEntry;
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
class TimetableEntryRepositoryTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    private TimetableEntryRepository repository;

    @Autowired
    private TeacherLessonAssignmentRepository lessonAssignmentRepository;

    @Autowired
    private TeacherRepository teacherRepository;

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
    void savesTimetableEntryAndPopulatesAuditColumns() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();

        TimetableEntry saved = repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 3));

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getTeacherLessonAssignmentId()).isEqualTo(lessonAssignment.getId());
        assertThat(saved.getTeacherId()).isEqualTo(lessonAssignment.getTeacherId());
        assertThat(saved.getSchoolClassId()).isEqualTo(lessonAssignment.getSchoolClassId());
        assertThat(saved.getAcademicYearId()).isEqualTo(lessonAssignment.getAcademicYearId());
        assertThat(saved.getDayOfWeek()).isEqualTo(1);
        assertThat(saved.getPeriodNumber()).isEqualTo(3);
        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isNotNull();
        assertThat(saved.getCreatedBy()).isEqualTo("system");
        assertThat(saved.getUpdatedBy()).isEqualTo("system");
        assertThat(saved.getDeletedAt()).isNull();

        Optional<TimetableEntry> loaded = repository.findById(saved.getId());
        assertThat(loaded).isPresent();
        assertThat(loaded.get().getDayOfWeek()).isEqualTo(1);
        assertThat(loaded.get().getPeriodNumber()).isEqualTo(3);
    }

    @Test
    void recordsAuthenticatedUserInAuditColumns() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", null, List.of()));

        TimetableEntry saved = repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        2, 1));

        assertThat(saved.getCreatedBy()).isEqualTo("admin");
        assertThat(saved.getUpdatedBy()).isEqualTo("admin");
    }

    @Test
    void enforcesTeacherLessonAssignmentForeignKey() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();

        // Nonexistent lesson assignment id: DB FK must reject the insert.
        assertThatThrownBy(() -> repository.saveAndFlush(
                timetableEntry(UUID.randomUUID(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 1)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueClassSlotWithinAcademicYear() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 2));

        // Same class, same year, same day and period: must be rejected.
        assertThatThrownBy(() -> repository.saveAndFlush(
                timetableEntry(UUID.randomUUID(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 2)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void enforcesUniqueTeacherSlotWithinAcademicYear() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 2));

        // Same teacher, same year, same day and period: must be rejected,
        // even for a different class and lesson assignment.
        assertThatThrownBy(() -> repository.saveAndFlush(
                timetableEntry(UUID.randomUUID(), lessonAssignment.getTeacherId(),
                        UUID.randomUUID(), lessonAssignment.getAcademicYearId(),
                        1, 2)))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void allowsSameSlotForDifferentClassAndDifferentTeacher() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        Teacher otherTeacher = teacherRepository.saveAndFlush(teacher("T2"));
        TeacherLessonAssignment otherAssignment = teacherLessonAssignmentRepositorySave(
                otherTeacher.getId(), lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId());

        repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 2));

        TimetableEntry saved = repository.saveAndFlush(
                timetableEntry(otherAssignment.getId(), otherTeacher.getId(),
                        UUID.randomUUID(), lessonAssignment.getAcademicYearId(),
                        1, 2));

        assertThat(saved.getId()).isNotNull();
    }

    @Test
    void existsByTeacherLessonAssignmentIdReturnsTrueWhenTimetabled() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 3));
        entityManager.clear();

        assertThat(repository.existsByTeacherLessonAssignmentId(lessonAssignment.getId())).isTrue();
    }

    @Test
    void existsByTeacherLessonAssignmentIdReturnsFalseWhenNotTimetabled() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();

        assertThat(repository.existsByTeacherLessonAssignmentId(lessonAssignment.getId())).isFalse();
    }

    @Test
    void existsByTeacherLessonAssignmentIdExcludesSoftDeletedEntries() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        TimetableEntry saved = repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 3));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.existsByTeacherLessonAssignmentId(lessonAssignment.getId())).isFalse();
    }

    @Test
    void softDeletedTimetableEntryIsHiddenFromQueries() {
        TeacherLessonAssignment lessonAssignment = existingLessonAssignment();
        TimetableEntry saved = repository.saveAndFlush(
                timetableEntry(lessonAssignment.getId(), lessonAssignment.getTeacherId(),
                        lessonAssignment.getSchoolClassId(), lessonAssignment.getAcademicYearId(),
                        1, 3));

        saved.markDeleted();
        repository.saveAndFlush(saved);
        entityManager.clear();

        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.findAll()).isEmpty();
    }

    private static TimetableEntry timetableEntry(UUID teacherLessonAssignmentId, UUID teacherId,
                                                 UUID schoolClassId, UUID academicYearId,
                                                 int dayOfWeek, int periodNumber) {
        return TimetableEntry.builder()
                .teacherLessonAssignmentId(teacherLessonAssignmentId)
                .teacherId(teacherId)
                .schoolClassId(schoolClassId)
                .academicYearId(academicYearId)
                .dayOfWeek(dayOfWeek)
                .periodNumber(periodNumber)
                .build();
    }

    private static Teacher teacher(String employeeId) {
        return Teacher.builder()
                .employeeId(employeeId)
                .build();
    }

    private TeacherLessonAssignment existingLessonAssignment() {
        AcademicYear year = academicYearRepository.saveAndFlush(
                academicYear("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false));
        GradeLevel gradeLevel = gradeLevelRepository.saveAndFlush(
                gradeLevel("TX1", "Test Grade 1", 10));
        SchoolClass schoolClass = schoolClassRepository.saveAndFlush(
                schoolClass("Grade 1-A", gradeLevel.getId(), year.getId(), 30));
        Teacher teacher = teacherRepository.saveAndFlush(teacher("T1"));

        return teacherLessonAssignmentRepositorySave(teacher.getId(), schoolClass.getId(), year.getId());
    }

    private TeacherLessonAssignment teacherLessonAssignmentRepositorySave(UUID teacherId,
                                                                                 UUID schoolClassId,
                                                                                 UUID academicYearId) {
        // TeacherLessonAssignment has no DB foreign keys (bare UUIDs), so subject_id
        // can reference a non-existent subject table row.
        return lessonAssignmentRepository.saveAndFlush(
                TeacherLessonAssignment.builder()
                        .teacherId(teacherId)
                        .schoolClassId(schoolClassId)
                        .academicYearId(academicYearId)
                        .subjectId(UUID.randomUUID())
                        .build());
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
}
