package com.schoolmanagement.gradelevel.controller;

import com.schoolmanagement.gradelevel.dto.GradeLevelRequest;
import com.schoolmanagement.gradelevel.dto.GradeLevelResponse;
import com.schoolmanagement.gradelevel.service.GradeLevelService;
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
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GradeLevelController.class)
@AutoConfigureMockMvc(addFilters = false)
class GradeLevelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GradeLevelService gradeLevelService;

    @Test
    void createReturns201WithCreatedGradeLevel() throws Exception {
        GradeLevelResponse response = response(UUID.randomUUID(), "KG1", "KG1", 1);
        when(gradeLevelService.create(any(GradeLevelRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/grade-levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "KG1",
                                  "name": "KG1",
                                  "level": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.code").value("KG1"))
                .andExpect(jsonPath("$.name").value("KG1"))
                .andExpect(jsonPath("$.level").value(1))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/grade-levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": " ",
                                  "name": " ",
                                  "level": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels"))
                .andExpect(jsonPath("$.validationErrors.code").exists())
                .andExpect(jsonPath("$.validationErrors.name").exists())
                .andExpect(jsonPath("$.validationErrors.level").exists());

        verify(gradeLevelService, never()).create(any());
    }

    @Test
    void createReturns409EnvelopeWhenCodeAlreadyExists() throws Exception {
        when(gradeLevelService.create(any(GradeLevelRequest.class)))
                .thenThrow(new ConflictException("Grade level already exists: KG1"));

        mockMvc.perform(post("/api/v1/grade-levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "KG1",
                                  "name": "KG1",
                                  "level": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Grade level already exists: KG1"))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels"));
    }

    @Test
    void createReturns409EnvelopeWhenLevelAlreadyExists() throws Exception {
        when(gradeLevelService.create(any(GradeLevelRequest.class)))
                .thenThrow(new ConflictException("Grade level already exists: 1"));

        mockMvc.perform(post("/api/v1/grade-levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "KG1",
                                  "name": "KG1",
                                  "level": 1
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("Grade level already exists: 1"))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels"));
    }

    @Test
    void createReturns400EnvelopeWhenLevelIsNotSequential() throws Exception {
        when(gradeLevelService.create(any(GradeLevelRequest.class)))
                .thenThrow(new BadRequestException("Levels must be sequential, starting at 1"));

        mockMvc.perform(post("/api/v1/grade-levels")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "G3",
                                  "name": "Grade 3",
                                  "level": 3
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Levels must be sequential, starting at 1"))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels"));
    }

    @Test
    void findAllReturnsGradeLevels() throws Exception {
        UUID id = UUID.randomUUID();
        when(gradeLevelService.findAll()).thenReturn(List.of(
                response(id, "KG1", "KG1", 1)));

        mockMvc.perform(get("/api/v1/grade-levels"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id.toString()))
                .andExpect(jsonPath("$[0].code").value("KG1"))
                .andExpect(jsonPath("$[0].level").value(1));
    }

    @Test
    void findByIdReturnsGradeLevel() throws Exception {
        UUID id = UUID.randomUUID();
        when(gradeLevelService.findById(id)).thenReturn(
                response(id, "KG1", "KG1", 1));

        mockMvc.perform(get("/api/v1/grade-levels/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("KG1"));
    }

    @Test
    void findByIdReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(gradeLevelService.findById(id))
                .thenThrow(new ResourceNotFoundException("Grade level not found: " + id));

        mockMvc.perform(get("/api/v1/grade-levels/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Grade level not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels/" + id));
    }

    @Test
    void findByIdReturns400EnvelopeForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/grade-levels/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'id'"))
                .andExpect(jsonPath("$.path").value("/api/v1/grade-levels/not-a-uuid"));
    }

    @Test
    void updateReturnsUpdatedGradeLevel() throws Exception {
        UUID id = UUID.randomUUID();
        when(gradeLevelService.update(any(UUID.class), any(GradeLevelRequest.class)))
                .thenReturn(response(id, "KG2", "Kindergarten 1", 1));

        mockMvc.perform(put("/api/v1/grade-levels/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "KG2",
                                  "name": "Kindergarten 1",
                                  "level": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.code").value("KG2"))
                .andExpect(jsonPath("$.name").value("Kindergarten 1"));

        verify(gradeLevelService).update(eq(id), any());
    }

    @Test
    void updateReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(gradeLevelService.update(any(UUID.class), any(GradeLevelRequest.class)))
                .thenThrow(new ResourceNotFoundException("Grade level not found: " + id));

        mockMvc.perform(put("/api/v1/grade-levels/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "KG1",
                                  "name": "KG1",
                                  "level": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/grade-levels/{id}", id))
                .andExpect(status().isNoContent());

        verify(gradeLevelService).delete(id);
    }

    @Test
    void deleteReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        org.mockito.Mockito.doThrow(new ResourceNotFoundException("Grade level not found: " + id))
                .when(gradeLevelService).delete(id);

        mockMvc.perform(delete("/api/v1/grade-levels/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"));
    }

    private static GradeLevelResponse response(UUID id, String code, String name, int level) {
        return GradeLevelResponse.builder()
                .id(id)
                .code(code)
                .name(name)
                .level(level)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
