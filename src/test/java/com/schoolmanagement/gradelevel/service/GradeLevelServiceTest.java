package com.schoolmanagement.gradelevel.service;

import com.schoolmanagement.gradelevel.dto.GradeLevelRequest;
import com.schoolmanagement.gradelevel.dto.GradeLevelResponse;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import com.schoolmanagement.gradelevel.mapper.GradeLevelMapper;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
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
class GradeLevelServiceTest {

    @Mock
    private GradeLevelRepository repository;

    private final GradeLevelMapper mapper = Mappers.getMapper(GradeLevelMapper.class);

    private GradeLevelService service;

    @BeforeEach
    void setUp() {
        service = new GradeLevelService(repository, mapper);
    }

    @Test
    void createSavesGradeLevelWithRequestDetails() {
        GradeLevelRequest request = request("KG1", "KG1", 1);
        when(repository.existsByCode("KG1")).thenReturn(false);
        when(repository.save(any(GradeLevel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GradeLevelResponse response = service.create(request);

        ArgumentCaptor<GradeLevel> captor = ArgumentCaptor.forClass(GradeLevel.class);
        verify(repository).save(captor.capture());
        GradeLevel saved = captor.getValue();
        assertThat(saved.getCode()).isEqualTo("KG1");
        assertThat(saved.getName()).isEqualTo("KG1");
        assertThat(saved.getLevel()).isEqualTo(1);
        assertThat(saved.getId()).isNotNull();

        assertThat(response.getId()).isEqualTo(saved.getId());
        assertThat(response.getCode()).isEqualTo("KG1");
        assertThat(response.getName()).isEqualTo("KG1");
        assertThat(response.getLevel()).isEqualTo(1);
    }

    @Test
    void createRejectsDuplicateCode() {
        GradeLevelRequest request = request("KG1", "KG1", 1);
        when(repository.existsByCode("KG1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("KG1");

        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsDuplicateLevel() {
        GradeLevelRequest request = request("KG1", "KG1", 1);
        when(repository.existsByLevel(1)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("level");

        verify(repository, never()).save(any());
    }

    @Test
    void createRequiresLevelOneWhenNoLevelsExist() {
        GradeLevelRequest request = request("KG1", "KG1", 2);
        when(repository.existsByLevel(2)).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of());

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("sequential");

        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsGapInSequence() {
        GradeLevel existing = level("KG1", "KG1", 1);
        GradeLevelRequest request = request("G2", "Grade 2", 3);
        when(repository.existsByLevel(3)).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of(existing));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("sequential");

        verify(repository, never()).save(any());
    }

    @Test
    void createAcceptsSequentialLevelsStartingAtOne() {
        GradeLevelRequest first = request("KG1", "KG1", 1);
        when(repository.existsByCode("KG1")).thenReturn(false);
        when(repository.existsByLevel(1)).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of());
        when(repository.save(any(GradeLevel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.create(first);

        GradeLevelRequest second = request("G2", "Grade 2", 2);
        GradeLevel savedFirst = level("KG1", "KG1", 1);
        when(repository.existsByCode("G2")).thenReturn(false);
        when(repository.existsByLevel(2)).thenReturn(false);
        when(repository.findAll()).thenReturn(List.of(savedFirst));
        when(repository.save(any(GradeLevel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GradeLevelResponse response = service.create(second);

        assertThat(response.getLevel()).isEqualTo(2);
    }

    @Test
    void findAllReturnsGradeLevelsOrderedByLevel() {
        GradeLevel first = level("KG1", "KG1", 1);
        GradeLevel second = level("G2", "Grade 2", 4);
        when(repository.findAllByOrderByLevelAsc()).thenReturn(List.of(first, second));

        List<GradeLevelResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getCode()).isEqualTo("KG1");
        assertThat(result.get(1).getCode()).isEqualTo("G2");
    }

    @Test
    void findByIdReturnsGradeLevel() {
        GradeLevel level = level("KG1", "KG1", 1);
        when(repository.findById(level.getId())).thenReturn(Optional.of(level));

        GradeLevelResponse result = service.findById(level.getId());

        assertThat(result.getId()).isEqualTo(level.getId());
        assertThat(result.getCode()).isEqualTo("KG1");
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateChangesCodeAndName() {
        GradeLevel entity = level("KG1", "KG1", 1);
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(repository.existsByCode("KG2")).thenReturn(false);
        when(repository.save(any(GradeLevel.class))).thenAnswer(invocation -> invocation.getArgument(0));

        GradeLevelResponse result = service.update(entity.getId(),
                request("KG2", "Kindergarten 1", 1));

        assertThat(result.getCode()).isEqualTo("KG2");
        assertThat(result.getName()).isEqualTo("Kindergarten 1");
        assertThat(entity.getCode()).isEqualTo("KG2");
        assertThat(entity.getName()).isEqualTo("Kindergarten 1");
    }

    @Test
    void updateRejectsDuplicateCode() {
        GradeLevel entity = level("KG1", "KG1", 1);
        GradeLevel other = level("KG2", "KG2", 2);
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(repository.existsByCode("KG2")).thenReturn(true);

        assertThatThrownBy(() -> service.update(entity.getId(),
                request("KG2", "KG2", 2)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("KG2");

        verify(repository, never()).save(any());
    }

    @Test
    void updateThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, request("KG1", "KG1", 1)))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSoftDeletesGradeLevelPreservingHistory() {
        GradeLevel entity = level("KG1", "KG1", 1);
        when(repository.findById(entity.getId())).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);

        service.delete(entity.getId());

        assertThat(entity.getDeletedAt()).isNotNull();
        verify(repository).save(entity);
    }

    @Test
    void deleteThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    private static GradeLevelRequest request(String code, String name, int level) {
        return GradeLevelRequest.builder()
                .code(code)
                .name(name)
                .level(level)
                .build();
    }

    private static GradeLevel level(String code, String name, int level) {
        return GradeLevel.builder()
                .code(code)
                .name(name)
                .level(level)
                .build();
    }
}
