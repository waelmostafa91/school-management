package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.SchoolClassRequest;
import com.schoolmanagement.academic.dto.SchoolClassResponse;
import com.schoolmanagement.academic.entity.SchoolClass;
import com.schoolmanagement.academic.mapper.SchoolClassMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.people.repository.EnrolmentRepository;
import com.schoolmanagement.people.repository.TeacherRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SchoolClassServiceTest {

    @Mock
    private SchoolClassRepository schoolClassRepository;

    @Mock
    private GradeLevelRepository gradeLevelRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    @Mock
    private TeacherRepository teacherRepository;

    @Mock
    private EnrolmentRepository enrolmentRepository;

    private final SchoolClassMapper mapper = Mappers.getMapper(SchoolClassMapper.class);

    private SchoolClassService service;

    @BeforeEach
    void setUp() {
        service = new SchoolClassService(schoolClassRepository, gradeLevelRepository,
                academicYearRepository, teacherRepository, enrolmentRepository, mapper);
    }

    @Test
    void createSavesClassWithinGradeLevelAndYear() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, null, 30);
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId("Grade 1-A", gradeLevelId, yearId))
                .thenReturn(false);
        when(schoolClassRepository.save(any(SchoolClass.class))).thenAnswer(invocation -> invocation.getArgument(0));

        SchoolClassResponse response = service.create(request);

        ArgumentCaptor<SchoolClass> captor = ArgumentCaptor.forClass(SchoolClass.class);
        verify(schoolClassRepository).save(captor.capture());
        SchoolClass saved = captor.getValue();
        assertThat(saved.getGradeLevelId()).isEqualTo(gradeLevelId);
        assertThat(saved.getAcademicYearId()).isEqualTo(yearId);
        assertThat(saved.getName()).isEqualTo("Grade 1-A");
        assertThat(saved.getCapacity()).isEqualTo(30);
        assertThat(saved.getHomeroomTeacherId()).isNull();
        assertThat(saved.getId()).isNotNull();

        assertThat(response.getGradeLevelId()).isEqualTo(gradeLevelId);
        assertThat(response.getAcademicYearId()).isEqualTo(yearId);
        assertThat(response.getName()).isEqualTo("Grade 1-A");
        assertThat(response.getCapacity()).isEqualTo(30);
    }

    @Test
    void createRejectsWhenGradeLevelDoesNotExist() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, null, 30);
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(false);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(gradeLevelId.toString());

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void createRejectsWhenAcademicYearDoesNotExist() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, null, 30);
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(false);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(yearId.toString());

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void createRejectsDuplicateClassNameWithinGradeLevelAndYear() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, null, 30);
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId("Grade 1-A", gradeLevelId, yearId))
                .thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Grade 1-A");

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void findAllReturnsClassesOrderedByName() {
        SchoolClass classB = schoolClass("Grade 1-B", UUID.randomUUID(), UUID.randomUUID(), 25);
        SchoolClass classA = schoolClass("Grade 1-A", UUID.randomUUID(), UUID.randomUUID(), 30);
        when(schoolClassRepository.findAllByOrderByNameAsc())
                .thenReturn(List.of(classA, classB));

        List<SchoolClassResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Grade 1-A");
        assertThat(result.get(1).getName()).isEqualTo("Grade 1-B");
    }

    @Test
    void findAllByGradeLevelIdReturnsClassesForThatGradeLevel() {
        UUID gradeLevelId = UUID.randomUUID();
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        SchoolClass classA = schoolClass("Grade 1-A", gradeLevelId, UUID.randomUUID(), 30);
        SchoolClass classB = schoolClass("Grade 1-B", gradeLevelId, UUID.randomUUID(), 25);
        when(schoolClassRepository.findByGradeLevelIdOrderByNameAsc(gradeLevelId))
                .thenReturn(List.of(classA, classB));

        List<SchoolClassResponse> result = service.findAllByGradeLevelId(gradeLevelId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Grade 1-A");
        assertThat(result.get(1).getName()).isEqualTo("Grade 1-B");
    }

    @Test
    void findAllByAcademicYearIdReturnsClassesForThatYear() {
        UUID yearId = UUID.randomUUID();
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        SchoolClass classA = schoolClass("Grade 1-A", UUID.randomUUID(), yearId, 30);
        SchoolClass classB = schoolClass("Grade 1-B", UUID.randomUUID(), yearId, 25);
        when(schoolClassRepository.findByAcademicYearIdOrderByNameAsc(yearId))
                .thenReturn(List.of(classA, classB));

        List<SchoolClassResponse> result = service.findAllByAcademicYearId(yearId);

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("Grade 1-A");
        assertThat(result.get(1).getName()).isEqualTo("Grade 1-B");
    }

    @Test
    void findByIdReturnsClass() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));

        SchoolClassResponse result = service.findById(schoolClass.getId());

        assertThat(result.getId()).isEqualTo(schoolClass.getId());
        assertThat(result.getName()).isEqualTo("Grade 1-A");
        assertThat(result.getGradeLevelId()).isEqualTo(gradeLevelId);
        assertThat(result.getAcademicYearId()).isEqualTo(yearId);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(schoolClassRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateUpdatesClassFields() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        SchoolClassRequest request = request("Grade 1-B", gradeLevelId, yearId, teacherId, 35);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(teacherRepository.existsById(teacherId)).thenReturn(true);
        when(schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId("Grade 1-B", gradeLevelId, yearId))
                .thenReturn(false);
        when(schoolClassRepository.save(schoolClass)).thenReturn(schoolClass);

        SchoolClassResponse result = service.update(schoolClass.getId(), request);

        assertThat(schoolClass.getName()).isEqualTo("Grade 1-B");
        assertThat(schoolClass.getHomeroomTeacherId()).isEqualTo(teacherId);
        assertThat(schoolClass.getCapacity()).isEqualTo(35);
        assertThat(result.getName()).isEqualTo("Grade 1-B");
        assertThat(result.getHomeroomTeacherId()).isEqualTo(teacherId);
        assertThat(result.getCapacity()).isEqualTo(35);
    }

    @Test
    void updateRejectsDuplicateClassNameWithinGradeLevelAndYear() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        SchoolClassRequest request = request("Grade 1-B", gradeLevelId, yearId, null, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(schoolClassRepository.existsByNameAndGradeLevelIdAndAcademicYearId("Grade 1-B", gradeLevelId, yearId))
                .thenReturn(true);

        assertThatThrownBy(() -> service.update(schoolClass.getId(), request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Grade 1-B");

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void updateThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", UUID.randomUUID(), UUID.randomUUID(), null, 30);
        when(schoolClassRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSoftDeletesClassPreservingHistory() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(schoolClassRepository.save(schoolClass)).thenReturn(schoolClass);

        service.delete(schoolClass.getId());

        assertThat(schoolClass.getDeletedAt()).isNotNull();
        verify(schoolClassRepository).save(schoolClass);
    }

    @Test
    void deleteThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(schoolClassRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void createRejectsWhenHomeroomTeacherDoesNotExist() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, teacherId, 30);
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(teacherRepository.existsById(teacherId)).thenReturn(false);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(teacherId.toString());

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void updateRejectsWhenHomeroomTeacherDoesNotExist() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        SchoolClassRequest request = request("Grade 1-A", gradeLevelId, yearId, teacherId, 35);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(gradeLevelRepository.existsById(gradeLevelId)).thenReturn(true);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(teacherRepository.existsById(teacherId)).thenReturn(false);

        assertThatThrownBy(() -> service.update(schoolClass.getId(), request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(teacherId.toString());

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void deleteRejectsWhenClassHasEnrolments() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(enrolmentRepository.existsByClassId(schoolClass.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.delete(schoolClass.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("enrolled");

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void deleteSucceedsWhenClassHasNoEnrolments() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));
        when(schoolClassRepository.save(schoolClass)).thenReturn(schoolClass);
        when(enrolmentRepository.existsByClassId(schoolClass.getId())).thenReturn(false);

        service.delete(schoolClass.getId());

        assertThat(schoolClass.getDeletedAt()).isNotNull();
        verify(schoolClassRepository).save(schoolClass);
    }

    @Test
    void createRejectsInvalidClassNamePattern() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassRequest request = request("Not a class name", gradeLevelId, yearId, null, 30);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("pattern");

        verify(schoolClassRepository, never()).save(any());
    }

    @Test
    void updateRejectsInvalidClassNamePattern() {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClass schoolClass = schoolClass("Grade 1-A", gradeLevelId, yearId, 30);
        SchoolClassRequest request = request("Not a class name", gradeLevelId, yearId, null, 30);
        when(schoolClassRepository.findById(schoolClass.getId())).thenReturn(Optional.of(schoolClass));

        assertThatThrownBy(() -> service.update(schoolClass.getId(), request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("pattern");

        verify(schoolClassRepository, never()).save(any());
    }

    private static SchoolClassRequest request(String name, UUID gradeLevelId, UUID academicYearId,
                                              UUID homeroomTeacherId, int capacity) {
        return SchoolClassRequest.builder()
                .name(name)
                .gradeLevelId(gradeLevelId)
                .academicYearId(academicYearId)
                .homeroomTeacherId(homeroomTeacherId)
                .capacity(capacity)
                .build();
    }

    private static SchoolClass schoolClass(String name, UUID gradeLevelId, UUID academicYearId, int capacity) {
        return SchoolClass.builder()
                .name(name)
                .gradeLevelId(gradeLevelId)
                .academicYearId(academicYearId)
                .capacity(capacity)
                .build();
    }
}
