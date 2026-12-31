package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.AcademicYearRequest;
import com.schoolmanagement.academic.dto.AcademicYearResponse;
import com.schoolmanagement.academic.entity.AcademicYear;
import com.schoolmanagement.academic.mapper.AcademicYearMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.academic.repository.TermRepository;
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

import java.time.LocalDate;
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
class AcademicYearServiceTest {

    @Mock
    private AcademicYearRepository repository;

    @Mock
    private TermRepository termRepository;

    @Mock
    private SchoolClassRepository schoolClassRepository;

    private final AcademicYearMapper mapper = Mappers.getMapper(AcademicYearMapper.class);

    private AcademicYearService service;

    @BeforeEach
    void setUp() {
        service = new AcademicYearService(repository, termRepository, schoolClassRepository, mapper);
    }

    @Test
    void createSavesInactiveAcademicYearWithRequestDetails() {
        AcademicYearRequest request = request("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        when(repository.existsByName("2026-2027")).thenReturn(false);
        when(repository.save(any(AcademicYear.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AcademicYearResponse response = service.create(request);

        ArgumentCaptor<AcademicYear> captor = ArgumentCaptor.forClass(AcademicYear.class);
        verify(repository).save(captor.capture());
        AcademicYear saved = captor.getValue();
        assertThat(saved.getName()).isEqualTo("2026-2027");
        assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(saved.getEndDate()).isEqualTo(LocalDate.of(2027, 6, 30));
        assertThat(saved.isActive()).isFalse();
        assertThat(saved.getId()).isNotNull();

        assertThat(response.getId()).isEqualTo(saved.getId());
        assertThat(response.getName()).isEqualTo("2026-2027");
        assertThat(response.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(response.getEndDate()).isEqualTo(LocalDate.of(2027, 6, 30));
        assertThat(response.isActive()).isFalse();
    }

    @Test
    void createRejectsDuplicateName() {
        AcademicYearRequest request = request("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        when(repository.existsByName("2026-2027")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("2026-2027");

        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsEndDateNotAfterStartDate() {
        AcademicYearRequest request = request("2026-2027", LocalDate.of(2027, 6, 30), LocalDate.of(2026, 9, 1));

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("End date");

        verify(repository, never()).save(any());
    }

    @Test
    void createRejectsOverlappingDateRange() {
        AcademicYearRequest request = request("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30));
        when(repository.existsByName("2026-2027")).thenReturn(false);
        when(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30))).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("overlaps");

        verify(repository, never()).save(any());
    }

    @Test
    void createAcceptsNonOverlappingDateRange() {
        AcademicYearRequest request = request("2027-2028", LocalDate.of(2027, 9, 1), LocalDate.of(2028, 6, 30));
        when(repository.existsByName("2027-2028")).thenReturn(false);
        when(repository.existsByEndDateGreaterThanEqualAndStartDateLessThanEqual(
                LocalDate.of(2027, 9, 1), LocalDate.of(2028, 6, 30))).thenReturn(false);
        when(repository.save(any(AcademicYear.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AcademicYearResponse response = service.create(request);

        assertThat(response.getName()).isEqualTo("2027-2028");
        assertThat(response.isActive()).isFalse();
        verify(repository).save(any(AcademicYear.class));
    }

    @Test
    void findAllReturnsMappedAcademicYears() {
        AcademicYear first = year("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), false);
        AcademicYear second = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true);
        when(repository.findAll(any(org.springframework.data.domain.Sort.class))).thenReturn(List.of(second, first));

        List<AcademicYearResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getName()).isEqualTo("2026-2027");
        assertThat(result.get(0).isActive()).isTrue();
        assertThat(result.get(1).getName()).isEqualTo("2025-2026");
    }

    @Test
    void findByIdReturnsAcademicYear() {
        AcademicYear year = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true);
        when(repository.findById(year.getId())).thenReturn(Optional.of(year));

        AcademicYearResponse result = service.findById(year.getId());

        assertThat(result.getId()).isEqualTo(year.getId());
        assertThat(result.getName()).isEqualTo("2026-2027");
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
    void findActiveReturnsActiveAcademicYear() {
        AcademicYear active = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true);
        when(repository.findByActiveTrue()).thenReturn(Optional.of(active));

        AcademicYearResponse result = service.findActive();

        assertThat(result.getId()).isEqualTo(active.getId());
        assertThat(result.isActive()).isTrue();
    }

    @Test
    void findActiveThrowsWhenNoActiveYearExists() {
        when(repository.findByActiveTrue()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findActive())
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("No active academic year");
    }

    @Test
    void activateDeactivatesOtherYearsBeforeActivatingTarget() {
        AcademicYear previous = year("2025-2026", LocalDate.of(2025, 9, 1), LocalDate.of(2026, 6, 30), true);
        AcademicYear target = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        when(repository.findById(target.getId())).thenReturn(Optional.of(target));
        when(repository.findAllByActiveTrue()).thenReturn(List.of(previous));
        when(repository.save(target)).thenReturn(target);

        AcademicYearResponse result = service.activate(target.getId());

        assertThat(result.isActive()).isTrue();
        assertThat(target.isActive()).isTrue();
        assertThat(previous.isActive()).isFalse();

        InOrder order = inOrder(repository);
        order.verify(repository).findById(target.getId());
        order.verify(repository).findAllByActiveTrue();
        order.verify(repository).flush();
        order.verify(repository).save(target);
    }

    @Test
    void activateAnAlreadyActiveYearKeepsItActive() {
        AcademicYear target = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true);
        when(repository.findById(target.getId())).thenReturn(Optional.of(target));
        when(repository.findAllByActiveTrue()).thenReturn(List.of(target));
        when(repository.save(target)).thenReturn(target);

        AcademicYearResponse result = service.activate(target.getId());

        assertThat(result.isActive()).isTrue();
        assertThat(target.isActive()).isTrue();
        verify(repository).flush();
    }

    @Test
    void activateThrowsWhenAcademicYearNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.activate(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());

        verify(repository, never()).flush();
    }

    @Test
    void deleteSoftDeletesAcademicYearWhenNoDependents() {
        AcademicYear year = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        when(repository.findById(year.getId())).thenReturn(Optional.of(year));
        when(termRepository.existsByAcademicYearId(year.getId())).thenReturn(false);
        when(schoolClassRepository.existsByAcademicYearId(year.getId())).thenReturn(false);
        when(repository.save(year)).thenReturn(year);

        service.delete(year.getId());

        assertThat(year.getDeletedAt()).isNotNull();
        verify(repository).save(year);
    }

    @Test
    void deleteRejectsWhenTermsExist() {
        AcademicYear year = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        when(repository.findById(year.getId())).thenReturn(Optional.of(year));
        when(termRepository.existsByAcademicYearId(year.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.delete(year.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("terms");

        verify(repository, never()).save(any());
    }

    @Test
    void deleteRejectsWhenClassesExist() {
        AcademicYear year = year("2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        when(repository.findById(year.getId())).thenReturn(Optional.of(year));
        when(termRepository.existsByAcademicYearId(year.getId())).thenReturn(false);
        when(schoolClassRepository.existsByAcademicYearId(year.getId())).thenReturn(true);

        assertThatThrownBy(() -> service.delete(year.getId()))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("classes");

        verify(repository, never()).save(any());
    }

    @Test
    void deleteThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(repository, never()).save(any());
    }

    private static AcademicYearRequest request(String name, LocalDate startDate, LocalDate endDate) {
        return AcademicYearRequest.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .build();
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
