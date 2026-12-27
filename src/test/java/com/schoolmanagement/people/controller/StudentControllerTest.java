package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.StudentRequest;
import com.schoolmanagement.people.dto.StudentResponse;
import com.schoolmanagement.people.service.StudentService;
import com.schoolmanagement.common.exception.ApiError;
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

@WebMvcTest(StudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService studentService;

    @Test
    void createReturns201WithCreatedStudent() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID parentGuardianId = UUID.randomUUID();
        StudentResponse response = response(id, userId, parentGuardianId);
        when(studentService.create(any(StudentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/people/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "parentGuardianId": "%s"
                                }
                                """.formatted(userId, parentGuardianId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.parentGuardianId").value(parentGuardianId.toString()))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createReturns404EnvelopeWhenParentGuardianNotFound() throws Exception {
        UUID userId = UUID.randomUUID();
        UUID parentGuardianId = UUID.randomUUID();
        when(studentService.create(any(StudentRequest.class)))
                .thenThrow(new ResourceNotFoundException("Parent/Guardian not found: " + parentGuardianId));

        mockMvc.perform(post("/api/v1/people/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "parentGuardianId": "%s"
                                }
                                """.formatted(userId, parentGuardianId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Parent/Guardian not found: " + parentGuardianId));
    }

    @Test
    void listStudentsReturnsStudents() throws Exception {
        when(studentService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), null),
                response(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())));

        mockMvc.perform(get("/api/v1/people/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").isNotEmpty())
                .andExpect(jsonPath("$[1].userId").isNotEmpty());
    }

    @Test
    void getStudentReturnsStudent() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(studentService.findById(id)).thenReturn(response(id, userId, null));

        mockMvc.perform(get("/api/v1/people/students/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()));
    }

    @Test
    void getStudentReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(studentService.findById(id))
                .thenThrow(new ResourceNotFoundException("Student not found: " + id));

        mockMvc.perform(get("/api/v1/people/students/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Student not found: " + id));
    }

    @Test
    void updateReturnsUpdatedStudent() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID parentGuardianId = UUID.randomUUID();
        StudentResponse response = response(id, userId, parentGuardianId);
        when(studentService.update(any(UUID.class), any(StudentRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/people/students/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "parentGuardianId": "%s"
                                }
                                """.formatted(userId, parentGuardianId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.parentGuardianId").value(parentGuardianId.toString()));

        verify(studentService).update(any(UUID.class), any(StudentRequest.class));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/people/students/{id}", id))
                .andExpect(status().isNoContent());

        verify(studentService).delete(id);
    }

    @Test
    void deleteReturns409EnvelopeWhenEnrolmentsExist() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ConflictException("Cannot delete student with id " + id + " — enrolments exist"))
                .when(studentService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/people/students/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete student with id " + id + " — enrolments exist"));
    }

    private static StudentResponse response(UUID id, UUID userId, UUID parentGuardianId) {
        return StudentResponse.builder()
                .id(id)
                .userId(userId)
                .parentGuardianId(parentGuardianId)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
