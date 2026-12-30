package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.SchoolClassRequest;
import com.schoolmanagement.academic.dto.SchoolClassResponse;
import com.schoolmanagement.academic.service.SchoolClassService;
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

@WebMvcTest(SchoolClassController.class)
@AutoConfigureMockMvc(addFilters = false)
class SchoolClassControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private SchoolClassService schoolClassService;

    @Test
    void createReturns201WithCreatedClass() throws Exception {
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassResponse response = response(UUID.randomUUID(), gradeLevelId, yearId,
                "Grade 1-A", 30);
        when(schoolClassService.create(any(SchoolClassRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "capacity": 30
                                }
                                """.formatted(gradeLevelId, yearId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.gradeLevelId").value(gradeLevelId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.name").value("Grade 1-A"))
                .andExpect(jsonPath("$.capacity").value(30))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": " ",
                                  "gradeLevelId": null,
                                  "academicYearId": null,
                                  "capacity": 0
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes"))
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.gradeLevelId").exists())
                .andExpect(jsonPath("$.validationErrors.academicYearId").exists())
                .andExpect(jsonPath("$.validationErrors.capacity").exists());

        verify(schoolClassService, never()).create(any());
    }

    @Test
    void createReturns404EnvelopeWhenGradeLevelNotFound() throws Exception {
        UUID gradeLevelId = UUID.randomUUID();
        when(schoolClassService.create(any(SchoolClassRequest.class)))
                .thenThrow(new ResourceNotFoundException("Grade level not found: " + gradeLevelId));

        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "capacity": 30
                                }
                                """.formatted(gradeLevelId, UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Grade level not found: " + gradeLevelId))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes"));
    }

    @Test
    void createReturns404EnvelopeWhenAcademicYearNotFound() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(schoolClassService.create(any(SchoolClassRequest.class)))
                .thenThrow(new ResourceNotFoundException("Academic year not found: " + yearId));

        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "capacity": 30
                                }
                                """.formatted(UUID.randomUUID(), yearId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Academic year not found: " + yearId))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes"));
    }

    @Test
    void createReturns409EnvelopeWhenClassNameAlreadyExists() throws Exception {
        when(schoolClassService.create(any(SchoolClassRequest.class)))
                .thenThrow(new ConflictException("Class already exists in this grade level and academic year: Grade 1-A"));

        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "capacity": 30
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Class already exists in this grade level and academic year: Grade 1-A"))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes"));
    }

    @Test
    void createReturns400EnvelopeForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/school-classes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes"));
    }

    @Test
    void listAllReturnsClasses() throws Exception {
        when(schoolClassService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Grade 1-A", 30),
                response(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), "Grade 1-B", 25)));

        mockMvc.perform(get("/api/v1/school-classes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Grade 1-A"))
                .andExpect(jsonPath("$[0].capacity").value(30))
                .andExpect(jsonPath("$[1].name").value("Grade 1-B"))
                .andExpect(jsonPath("$[1].capacity").value(25));
    }

    @Test
    void listByGradeLevelReturnsClassesForThatGradeLevel() throws Exception {
        UUID gradeLevelId = UUID.randomUUID();
        when(schoolClassService.findAllByGradeLevelId(gradeLevelId)).thenReturn(List.of(
                response(UUID.randomUUID(), gradeLevelId, UUID.randomUUID(), "Grade 1-A", 30)));

        mockMvc.perform(get("/api/v1/grade-levels/{id}/school-classes", gradeLevelId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Grade 1-A"))
                .andExpect(jsonPath("$[0].gradeLevelId").value(gradeLevelId.toString()));
    }

    @Test
    void listByAcademicYearReturnsClassesForThatYear() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(schoolClassService.findAllByAcademicYearId(yearId)).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), yearId, "Grade 1-A", 30)));

        mockMvc.perform(get("/api/v1/academic-years/{id}/school-classes", yearId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Grade 1-A"))
                .andExpect(jsonPath("$[0].academicYearId").value(yearId.toString()));
    }

    @Test
    void getClassReturnsClass() throws Exception {
        UUID id = UUID.randomUUID();
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(schoolClassService.findById(id)).thenReturn(
                response(id, gradeLevelId, yearId, "Grade 1-A", 30));

        mockMvc.perform(get("/api/v1/school-classes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Grade 1-A"))
                .andExpect(jsonPath("$.gradeLevelId").value(gradeLevelId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()));
    }

    @Test
    void getClassReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(schoolClassService.findById(id))
                .thenThrow(new ResourceNotFoundException("School class not found: " + id));

        mockMvc.perform(get("/api/v1/school-classes/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("School class not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes/" + id));
    }

    @Test
    void getClassReturns400EnvelopeForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/school-classes/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path").value("/api/v1/school-classes/not-a-uuid"));
    }

    @Test
    void updateReturnsUpdatedClass() throws Exception {
        UUID id = UUID.randomUUID();
        UUID gradeLevelId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        SchoolClassResponse response = response(id, gradeLevelId, yearId, "Grade 1-A (updated)", 35);
        when(schoolClassService.update(any(UUID.class), any(SchoolClassRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/school-classes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A (updated)",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "homeroomTeacherId": null,
                                  "capacity": 35
                                }
                                """.formatted(gradeLevelId, yearId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.name").value("Grade 1-A (updated)"))
                .andExpect(jsonPath("$.capacity").value(35));

        verify(schoolClassService).update(any(UUID.class), any(SchoolClassRequest.class));
    }

    @Test
    void updateReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(schoolClassService.update(any(UUID.class), any(SchoolClassRequest.class)))
                .thenThrow(new ResourceNotFoundException("School class not found: " + id));

        mockMvc.perform(put("/api/v1/school-classes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Grade 1-A",
                                  "gradeLevelId": "%s",
                                  "academicYearId": "%s",
                                  "capacity": 30
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("School class not found: " + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/school-classes/{id}", id))
                .andExpect(status().isNoContent());

        verify(schoolClassService).delete(id);
    }

    @Test
    void deleteReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("School class not found: " + id))
                .when(schoolClassService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/school-classes/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("School class not found: " + id));
    }

    @Test
    void deleteReturns409EnvelopeWhenClassHasEnrolments() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ConflictException("Cannot delete school class Grade 1-A because students are enrolled in it"))
                .when(schoolClassService)
                .delete(id);

        mockMvc.perform(delete("/api/v1/school-classes/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete school class Grade 1-A because students are enrolled in it"));
    }

    private static SchoolClassResponse response(UUID id, UUID gradeLevelId, UUID academicYearId,
                                                String name, int capacity) {
        return SchoolClassResponse.builder()
                .id(id)
                .gradeLevelId(gradeLevelId)
                .academicYearId(academicYearId)
                .homeroomTeacherId(null)
                .name(name)
                .capacity(capacity)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
