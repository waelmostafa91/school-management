package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.AcademicYearRequest;
import com.schoolmanagement.academic.dto.AcademicYearResponse;
import com.schoolmanagement.academic.service.AcademicYearService;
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

@WebMvcTest(AcademicYearController.class)
@AutoConfigureMockMvc(addFilters = false)
class AcademicYearControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AcademicYearService academicYearService;

    @Test
    void createReturns201WithCreatedAcademicYear() throws Exception {
        AcademicYearResponse response = response(UUID.randomUUID(), "2026-2027",
                LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), false);
        when(academicYearService.create(any(AcademicYearRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "2026-2027",
                                  "startDate": "2026-09-01",
                                  "endDate": "2027-06-30"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.name").value("2026-2027"))
                .andExpect(jsonPath("$.startDate").value("2026-09-01"))
                .andExpect(jsonPath("$.endDate").value("2027-06-30"))
                .andExpect(jsonPath("$.isActive").value(false))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "startDate": null,
                                  "endDate": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.startDate").exists())
                .andExpect(jsonPath("$.validationErrors.endDate").exists());

        verify(academicYearService, never()).create(any());
    }

    @Test
    void createReturns400EnvelopeWhenEndDateNotAfterStartDate() throws Exception {
        when(academicYearService.create(any(AcademicYearRequest.class)))
                .thenThrow(new com.schoolmanagement.common.exception.BadRequestException("End date must be after start date"));

        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "2026-2027",
                                  "startDate": "2027-06-30",
                                  "endDate": "2026-09-01"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("End date must be after start date"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years"));
    }

    @Test
    void createReturns400EnvelopeWhenDateRangesOverlap() throws Exception {
        when(academicYearService.create(any(AcademicYearRequest.class)))
                .thenThrow(new com.schoolmanagement.common.exception.BadRequestException(
                        "Date range overlaps with an existing academic year"));

        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "2026-2027",
                                  "startDate": "2026-09-01",
                                  "endDate": "2027-06-30"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Date range overlaps with an existing academic year"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years"));
    }

    @Test
    void createReturns400EnvelopeForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years"));
    }

    @Test
    void createReturns409EnvelopeWhenNameAlreadyExists() throws Exception {
        when(academicYearService.create(any(AcademicYearRequest.class)))
                .thenThrow(new ConflictException("Academic year already exists: 2026-2027"));

        mockMvc.perform(post("/api/v1/academic-years")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "2026-2027",
                                  "startDate": "2026-09-01",
                                  "endDate": "2027-06-30"
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Academic year already exists: 2026-2027"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years"));
    }

    @Test
    void findAllReturnsAcademicYears() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.findAll()).thenReturn(List.of(
                response(id, "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true)));

        mockMvc.perform(get("/api/v1/academic-years"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].name").value("2026-2027"))
                .andExpect(jsonPath("$[0].isActive").value(true));
    }

    @Test
    void findByIdReturnsAcademicYear() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.findById(id)).thenReturn(
                response(id, "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        mockMvc.perform(get("/api/v1/academic-years/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("2026-2027"))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void findByIdReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.findById(id))
                .thenThrow(new ResourceNotFoundException("Academic year not found: " + id));

        mockMvc.perform(get("/api/v1/academic-years/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Academic year not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + id));
    }

    @Test
    void findByIdReturns400EnvelopeForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/academic-years/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/not-a-uuid"));
    }

    @Test
    void findActiveReturnsActiveAcademicYear() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.findActive()).thenReturn(
                response(id, "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        mockMvc.perform(get("/api/v1/academic-years/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.isActive").value(true));
    }

    @Test
    void findActiveReturns404EnvelopeWhenNoActiveYearExists() throws Exception {
        when(academicYearService.findActive())
                .thenThrow(new ResourceNotFoundException("No active academic year found"));

        mockMvc.perform(get("/api/v1/academic-years/active"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("No active academic year found"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/active"));
    }

    @Test
    void activateReturnsActivatedAcademicYear() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.activate(id)).thenReturn(
                response(id, "2026-2027", LocalDate.of(2026, 9, 1), LocalDate.of(2027, 6, 30), true));

        mockMvc.perform(put("/api/v1/academic-years/{id}/activate", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.isActive").value(true));

        verify(academicYearService).activate(id);
    }

    @Test
    void activateReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(academicYearService.activate(id))
                .thenThrow(new ResourceNotFoundException("Academic year not found: " + id));

        mockMvc.perform(put("/api/v1/academic-years/{id}/activate", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + id + "/activate"));
    }

    @Test
    void deleteReturns204WhenNoDependents() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/academic-years/{id}", id))
                .andExpect(status().isNoContent());

        verify(academicYearService).delete(id);
    }

    @Test
    void deleteReturns409EnvelopeWhenDependentsExist() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ConflictException("Cannot delete academic year 2026-2027 because terms exist for it"))
                .when(academicYearService)
                .delete(id);

        mockMvc.perform(delete("/api/v1/academic-years/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete academic year 2026-2027 because terms exist for it"))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + id));
    }

    @Test
    void deleteReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Academic year not found: " + id))
                .when(academicYearService)
                .delete(id);

        mockMvc.perform(delete("/api/v1/academic-years/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Academic year not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/academic-years/" + id));
    }

    private static AcademicYearResponse response(UUID id, String name, LocalDate startDate, LocalDate endDate,
                                                 boolean active) {
        return AcademicYearResponse.builder()
                .id(id)
                .name(name)
                .startDate(startDate)
                .endDate(endDate)
                .active(active)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
