package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.TermRequest;
import com.schoolmanagement.academic.dto.TermResponse;
import com.schoolmanagement.academic.service.TermService;
import com.schoolmanagement.common.exception.BadRequestException;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TermController.class)
@AutoConfigureMockMvc(addFilters = false)
class TermControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TermService termService;

    @Test
    void createReturns201WithCreatedTerm() throws Exception {
        UUID yearId = UUID.randomUUID();
        TermResponse response = response(UUID.randomUUID(), yearId, "Term 1",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1);
        when(termService.create(any(UUID.class), any(TermRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-15",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.name").value("Term 1"))
                .andExpect(jsonPath("$.startDate").value("2026-09-01"))
                .andExpect(jsonPath("$.endDate").value("2026-12-15"))
                .andExpect(jsonPath("$.order").value(1))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        UUID yearId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "startDate": null,
                                  "endDate": null,
                                  "order": 9
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.startDate").exists())
                .andExpect(jsonPath("$.validationErrors.endDate").exists());

        verify(termService, never()).create(any(UUID.class), any());
    }

    @Test
    void createReturns404EnvelopeWhenAcademicYearNotFound() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new ResourceNotFoundException("Academic year not found: " + yearId));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-15",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Academic year not found: " + yearId))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns409EnvelopeWhenTermNameAlreadyExists() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new ConflictException("Term already exists in this academic year: Term 1"));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-15",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Term already exists in this academic year: Term 1"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns400EnvelopeWhenTermDatesAreOutsideAcademicYear() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new BadRequestException("Term dates must fall within academic year 2026-2027"));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2028-01-01",
                                  "endDate": "2028-03-31",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Term dates must fall within academic year 2026-2027"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns400EnvelopeWhenTermDatesOverlap() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new BadRequestException("Term dates overlap with an existing term in this academic year"));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 2",
                                  "startDate": "2026-11-01",
                                  "endDate": "2027-02-28",
                                  "order": 2
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Term dates overlap with an existing term in this academic year"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns400EnvelopeWhenTermOrderIsNotSequential() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new BadRequestException("Term orders must be sequential, starting at 1"));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-15",
                                  "order": 2
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Term orders must be sequential, starting at 1"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns409EnvelopeWhenTermOrderAlreadyExists() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.create(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new ConflictException("Term order already exists in this academic year: 1"));

        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 2",
                                  "startDate": "2027-01-01",
                                  "endDate": "2027-03-31",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Term order already exists in this academic year: 1"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void createReturns400EnvelopeForMalformedJson() throws Exception {
        UUID yearId = UUID.randomUUID();
        mockMvc.perform(post("/api/v1/academic-years/{yearId}/terms", yearId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + yearId + "/terms"));
    }

    @Test
    void listTermsReturnsTermsForYear() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(termService.findAllByAcademicYearId(yearId)).thenReturn(List.of(
                response(UUID.randomUUID(), yearId, "Term 1",
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1),
                response(UUID.randomUUID(), yearId, "Term 2",
                        LocalDate.of(2027, 1, 1), LocalDate.of(2027, 3, 31), 2)));

        mockMvc.perform(get("/api/v1/academic-years/{yearId}/terms", yearId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Term 1"))
                .andExpect(jsonPath("$[0].order").value(1))
                .andExpect(jsonPath("$[1].name").value("Term 2"))
                .andExpect(jsonPath("$[1].order").value(2));
    }

    @Test
    void getTermReturnsTerm() throws Exception {
        UUID id = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(termService.findById(id)).thenReturn(
                response(id, yearId, "Term 1",
                        LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 15), 1));

        mockMvc.perform(get("/api/v1/terms/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.name").value("Term 1"));
    }

    @Test
    void getTermReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(termService.findById(id))
                .thenThrow(new ResourceNotFoundException("Term not found: " + id));

        mockMvc.perform(get("/api/v1/terms/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Term not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/terms/" + id));
    }

    @Test
    void getTermReturns400EnvelopeForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/terms/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path").value("/api/v1/terms/not-a-uuid"));
    }

    @Test
    void updateReturnsUpdatedTerm() throws Exception {
        UUID id = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        TermResponse response = response(id, yearId, "Term 1 (updated)",
                LocalDate.of(2026, 9, 1), LocalDate.of(2026, 12, 20), 2);
        when(termService.update(any(UUID.class), any(TermRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/terms/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1 (updated)",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-20",
                                  "order": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Term 1 (updated)"))
                .andExpect(jsonPath("$.order").value(2));

        verify(termService).update(any(UUID.class), any(TermRequest.class));
    }

    @Test
    void updateReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(termService.update(any(UUID.class), any(TermRequest.class)))
                .thenThrow(new ResourceNotFoundException("Term not found: " + id));

        mockMvc.perform(put("/api/v1/terms/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Term 1",
                                  "startDate": "2026-09-01",
                                  "endDate": "2026-12-15",
                                  "order": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Term not found: " + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/terms/{id}", id))
                .andExpect(status().isNoContent());

        verify(termService).delete(id);
    }

    @Test
    void deleteReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Term not found: " + id))
                .when(termService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/terms/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Term not found: " + id));
    }

    private static TermResponse response(UUID id, UUID academicYearId, String name,
                                         LocalDate startDate, LocalDate endDate, int order) {
        return TermResponse.builder()
                .id(id)
                .academicYearId(academicYearId)
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .order(order)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
