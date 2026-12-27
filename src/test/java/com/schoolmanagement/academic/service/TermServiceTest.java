package com.schoolmanagement.academic.service;

import com.schoolmanagement.academic.dto.TermRequest;
import com.schoolmanagement.academic.dto.TermResponse;
import com.schoolmanagement.academic.entity.Term;
import com.schoolmanagement.academic.mapper.TermMapper;
import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.TermRepository;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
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
class TermServiceTest {

    @Mock
    private TermRepository termRepository;

    @Mock
    private AcademicYearRepository academicYearRepository;

    private final TermMapper mapper = Mappers.getMapper(TermMapper.class);

    private TermService service;

    @BeforeEach
    void setUp() {
        service = new TermService(termRepository, academicYearRepository, mapper);
    }

    @Test
    void createSavesTermWithinAcademicYear() {
        UUID yearId = UUID.randomUUID();
        TermRequest request = request("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(termRepository.existsByNameAndAcademicYearId("Term 1", yearId)).thenReturn(false);
        when(termRepository.save(any(Term.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TermResponse response = service.create(yearId, request);

        ArgumentCaptor<Term> captor = ArgumentCaptor.forClass(Term.class);
        verify(termRepository).save(captor.capture());
        Term saved = captor.getValue();
        assertThat(saved.getAcademicYearId()).isEqualTo(yearId);
        assertThat(saved.getName()).isEqualTo("Term 1");
        assertThat(saved.getStartDate()).isEqualTo(LocalDate.of(2026, 9, 1));
        assertThat(saved.getEndDate()).isEqualTo(LocalDate.of(2026, 12, 15));
        assertThat(saved.getOrder()).isEqualTo(1);
        assertThat(saved.getId()).isNotNull();

        assertThat(response.getAcademicYearId()).isEqualTo(yearId);
        assertThat(response.getName()).isEqualTo("Term 1");
        assertThat(response.getOrder()).isEqualTo(1);
    }

    @Test
    void createRejectsWhenAcademicYearDoesNotExist() {
        UUID yearId = UUID.randomUUID();
        TermRequest request = request("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1);
        when(academicYearRepository.existsById(yearId)).thenReturn(false);

        assertThatThrownBy(() -> service.create(yearId, request))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(yearId.toString());

        verify(termRepository, never()).save(any());
    }

    @Test
    void createRejectsDuplicateTermNameWithinYear() {
        UUID yearId = UUID.randomUUID();
        TermRequest request = request("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);
        when(termRepository.existsByNameAndAcademicYearId("Term 1", yearId)).thenReturn(true);

        assertThatThrownBy(() -> service.create(yearId, request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Term 1");

        verify(termRepository, never()).save(any());
    }

    @Test
    void createRejectsEndDateNotAfterStartDate() {
        UUID yearId = UUID.randomUUID();
        TermRequest request = request("Term 1", LocalDate.of(2026, 12, 15), LocalDate.of(2026, 9, 1), 1);
        when(academicYearRepository.existsById(yearId)).thenReturn(true);

        assertThatThrownBy(() -> service.create(yearId, request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("End date");

        verify(termRepository, never()).save(any());
    }

    @Test
    void findAllByAcademicYearIdReturnsTermsOrderedByOrder() {
        UUID yearId = UUID.randomUUID();
        Term term3 = term("Term 3", LocalDate.of(2026, 1, 1), LocalDate.of(2026, 3, 31), 3, yearId);
        Term term1 = term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearId);
        Term term2 = term("Term 2", LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31), 2, yearId);
        when(termRepository.findByAcademicYearIdOrderByOrderAsc(yearId))
                .thenReturn(List.of(term1, term2, term3));

        List<TermResponse> result = service.findAllByAcademicYearId(yearId);

        assertThat(result).hasSize(3);
        assertThat(result.get(0).getName()).isEqualTo("Term 1");
        assertThat(result.get(0).getOrder()).isEqualTo(1);
        assertThat(result.get(1).getName()).isEqualTo("Term 2");
        assertThat(result.get(2).getName()).isEqualTo("Term 3");
    }

    @Test
    void findByIdReturnsTerm() {
        UUID yearId = UUID.randomUUID();
        Term term = term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearId);
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));

        TermResponse result = service.findById(term.getId());

        assertThat(result.getId()).isEqualTo(term.getId());
        assertThat(result.getName()).isEqualTo("Term 1");
        assertThat(result.getAcademicYearId()).isEqualTo(yearId);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(termRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void updateUpdatesTermFields() {
        UUID yearId = UUID.randomUUID();
        Term term = term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearId);
        TermRequest request = request("Term 1 (updated)", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 20), 2);
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));
        when(termRepository.existsByNameAndAcademicYearId("Term 1 (updated)", yearId)).thenReturn(false);
        when(termRepository.save(term)).thenReturn(term);

        TermResponse result = service.update(term.getId(), request);

        assertThat(term.getName()).isEqualTo("Term 1 (updated)");
        assertThat(term.getEndDate()).isEqualTo(LocalDate.of(2026, 12, 20));
        assertThat(term.getOrder()).isEqualTo(2);
        assertThat(result.getName()).isEqualTo("Term 1 (updated)");
        assertThat(result.getOrder()).isEqualTo(2);
    }

    @Test
    void updateRejectsDuplicateTermNameWithinYear() {
        UUID yearId = UUID.randomUUID();
        Term term = term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearId);
        TermRequest request = request("Term 2", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 2);
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));
        when(termRepository.existsByNameAndAcademicYearId("Term 2", yearId)).thenReturn(true);

        assertThatThrownBy(() -> service.update(term.getId(), request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("Term 2");

        verify(termRepository, never()).save(any());
    }

    @Test
    void updateThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        TermRequest request = request("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1);
        when(termRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSoftDeletesTermPreservingHistory() {
        UUID yearId = UUID.randomUUID();
        Term term = term("Term 1", LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1, yearId);
        when(termRepository.findById(term.getId())).thenReturn(Optional.of(term));
        when(termRepository.save(term)).thenReturn(term);

        service.delete(term.getId());

        assertThat(term.getDeletedAt()).isNotNull();
        verify(termRepository).save(term);
    }

    @Test
    void deleteThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(termRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(termRepository, never()).save(any());
    }

    private static TermRequest request(String name, LocalDate startDate, LocalDate endDate, int order) {
        return TermRequest.builder()
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .order(order)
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
