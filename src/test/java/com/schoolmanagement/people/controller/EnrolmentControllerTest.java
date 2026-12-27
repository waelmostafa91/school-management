package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.EnrolmentRequest;
import com.schoolmanagement.people.dto.EnrolmentResponse;
import com.schoolmanagement.people.service.EnrolmentService;
import com.schoolmanagement.common.exception.ApiError;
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

@WebMvcTest(EnrolmentController.class)
@AutoConfigureMockMvc(addFilters = false)
class EnrolmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnrolmentService enrolmentService;

    @Test
    void createReturns201WithCreatedEnrolment() throws Exception {
        UUID id = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        EnrolmentResponse response = response(id, studentId, classId, yearId, LocalDate.of(2026, 9, 1));
        when(enrolmentService.create(any(EnrolmentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/people/enrolments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": "%s",
                                  "classId": "%s",
                                  "academicYearId": "%s",
                                  "enrolledAt": "2026-09-01"
                                }
                                """.formatted(studentId, classId, yearId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.studentId").value(studentId.toString()))
                .andExpect(jsonPath("$.classId").value(classId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.enrolledAt").value("2026-09-01"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createReturns400WhenKG1AgeCheckFails() throws Exception {
        UUID studentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(enrolmentService.create(any(EnrolmentRequest.class)))
                .thenThrow(new BadRequestException(
                        "Student must be 3 years old on October 1 to enrol in KG1. "
                                + "Birthdate 2024-10-02 is after cutoff 2023-10-01"));

        mockMvc.perform(post("/api/v1/people/enrolments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": "%s",
                                  "classId": "%s",
                                  "academicYearId": "%s",
                                  "enrolledAt": "2026-09-01"
                                }
                                """.formatted(studentId, classId, yearId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message")
                        .value("Student must be 3 years old on October 1 to enrol in KG1. "
                                + "Birthdate 2024-10-02 is after cutoff 2023-10-01"));
    }

    @Test
    void createReturns404EnvelopeWhenStudentNotFound() throws Exception {
        UUID studentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(enrolmentService.create(any(EnrolmentRequest.class)))
                .thenThrow(new ResourceNotFoundException("Student not found: " + studentId));

        mockMvc.perform(post("/api/v1/people/enrolments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "studentId": "%s",
                                  "classId": "%s",
                                  "academicYearId": "%s"
                                }
                                """.formatted(studentId, classId, yearId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Student not found: " + studentId));
    }

    @Test
    void listEnrolmentsReturnsEnrolments() throws Exception {
        when(enrolmentService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), LocalDate.of(2026, 9, 1))));

        mockMvc.perform(get("/api/v1/people/enrolments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].studentId").isNotEmpty());
    }

    @Test
    void getEnrolmentReturnsEnrolment() throws Exception {
        UUID id = UUID.randomUUID();
        UUID studentId = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(enrolmentService.findById(id)).thenReturn(response(id, studentId, classId, yearId, LocalDate.of(2026, 9, 1)));

        mockMvc.perform(get("/api/v1/people/enrolments/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.studentId").value(studentId.toString()));
    }

    @Test
    void getEnrolmentReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(enrolmentService.findById(id))
                .thenThrow(new ResourceNotFoundException("Enrolment not found: " + id));

        mockMvc.perform(get("/api/v1/people/enrolments/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Enrolment not found: " + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/people/enrolments/{id}", id))
                .andExpect(status().isNoContent());

        verify(enrolmentService).delete(id);
    }

    private static EnrolmentResponse response(UUID id, UUID studentId, UUID classId, UUID yearId, LocalDate enrolledAt) {
        return EnrolmentResponse.builder()
                .id(id)
                .studentId(studentId)
                .classId(classId)
                .academicYearId(yearId)
                .enrolledAt(enrolledAt)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
