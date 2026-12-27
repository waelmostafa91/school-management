package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.ParentGuardianRequest;
import com.schoolmanagement.people.dto.ParentGuardianResponse;
import com.schoolmanagement.people.service.ParentGuardianService;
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

@WebMvcTest(ParentGuardianController.class)
@AutoConfigureMockMvc(addFilters = false)
class ParentGuardianControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ParentGuardianService parentGuardianService;

    @Test
    void createReturns201WithCreatedParentGuardian() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        ParentGuardianResponse response = response(id, userId, "555-1234", "parent@example.com", "father");
        when(parentGuardianService.create(any(ParentGuardianRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/people/parents")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "userId": "%s",
                                  "phone": "555-1234",
                                  "email": "parent@example.com",
                                  "relationship": "father"
                                }
                                """.formatted(userId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.phone").value("555-1234"))
                .andExpect(jsonPath("$.relationship").value("father"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void listParentsReturnsParents() throws Exception {
        when(parentGuardianService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), UUID.randomUUID(), "555-1234", "a@b.com", "father"),
                response(UUID.randomUUID(), UUID.randomUUID(), "555-5678", "c@d.com", "mother")));

        mockMvc.perform(get("/api/v1/people/parents"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].relationship").value("father"))
                .andExpect(jsonPath("$[1].relationship").value("mother"));
    }

    @Test
    void getParentGuardianReturnsParentGuardian() throws Exception {
        UUID id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        when(parentGuardianService.findById(id)).thenReturn(response(id, userId, "555-1234", "a@b.com", "father"));

        mockMvc.perform(get("/api/v1/people/parents/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.relationship").value("father"));
    }

    @Test
    void getParentGuardianReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(parentGuardianService.findById(id))
                .thenThrow(new ResourceNotFoundException("Parent/Guardian not found: " + id));

        mockMvc.perform(get("/api/v1/people/parents/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Parent/Guardian not found: " + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/people/parents/{id}", id))
                .andExpect(status().isNoContent());

        verify(parentGuardianService).delete(id);
    }

    @Test
    void deleteReturns409EnvelopeWhenStudentsExist() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ConflictException("Cannot delete parent/guardian with id " + id + " — students exist"))
                .when(parentGuardianService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/people/parents/{id}", id))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Cannot delete parent/guardian with id " + id + " — students exist"));
    }

    private static ParentGuardianResponse response(UUID id, UUID userId, String phone, String email, String relationship) {
        return ParentGuardianResponse.builder()
                .id(id)
                .userId(userId)
                .phone(phone)
                .email(email)
                .relationship(relationship)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
