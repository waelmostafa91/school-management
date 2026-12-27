package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.TeacherRequest;
import com.schoolmanagement.people.dto.TeacherResponse;
import com.schoolmanagement.people.service.TeacherService;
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

@WebMvcTest(TeacherController.class)
@AutoConfigureMockMvc(addFilters = false)
class TeacherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TeacherService teacherService;

    @Test
    void createReturns201WithCreatedTeacher() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        TeacherResponse response = response(id, userId, "EMP-001");
        when(teacherService.create(any(TeacherRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/people/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "employeeId": "EMP-001"
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.employeeId").value("EMP-001"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createReturns409EnvelopeWhenEmployeeIdAlreadyExists() throws Exception {
        UUID userId = UUID.randomUUID();
        when(teacherService.create(any(TeacherRequest.class)))
                .thenThrow(new ConflictException("Employee ID already exists: EMP-001"));

        mockMvc.perform(post("/api/v1/people/teachers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "employeeId": "EMP-001"
                                }
                                """.formatted(userId)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Employee ID already exists: EMP-001"));
    }

    @Test
    void listTeachersReturnsTeachers() throws Exception {
        when(teacherService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), "EMP-001"),
                response(UUID.randomUUID(), UUID.randomUUID(), "EMP-002")));

        mockMvc.perform(get("/api/v1/people/teachers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].employeeId").value("EMP-001"))
                .andExpect(jsonPath("$[1].employeeId").value("EMP-002"));
    }

    @Test
    void getTeacherReturnsTeacher() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(teacherService.findById(id)).thenReturn(response(id, userId, "EMP-001"));

        mockMvc.perform(get("/api/v1/people/teachers/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.employeeId").value("EMP-001"));
    }

    @Test
    void getTeacherReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(teacherService.findById(id))
                .thenThrow(new ResourceNotFoundException("Teacher not found: " + id));

        mockMvc.perform(get("/api/v1/people/teachers/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Teacher not found: " + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/people/teachers/{id}", id))
                .andExpect(status().isNoContent());

        verify(teacherService).delete(id);
    }

    @Test
    void deleteReturns409EnvelopeWhenHomeroomTeacher() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ConflictException("Cannot delete teacher with id " + id + " — assigned as homeroom teacher of a class"))
                .when(teacherService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/people/teachers/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete teacher with id " + id + " — assigned as homeroom teacher of a class"));
    }

    private static TeacherResponse response(UUID id, UUID userId, String employeeId) {
        return TeacherResponse.builder()
                .id(id)
                .userId(userId)
                .employeeId(employeeId)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
