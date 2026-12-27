package com.schoolmanagement.security.controller;

import com.schoolmanagement.security.dto.UserRequest;
import com.schoolmanagement.security.dto.UserResponse;
import com.schoolmanagement.security.service.UserService;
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

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void createReturns201WithCreatedUser() throws Exception {
        UUID userId = UUID.randomUUID();
        UserResponse response = response(userId, "jdoe", "jdoe@example.com", "STUDENT", true);
        when(userService.create(any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "jdoe",
                                  "email": "jdoe@example.com",
                                  "password": "password123",
                                  "role": "STUDENT",
                                  "enabled": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.username").value("jdoe"))
                .andExpect(jsonPath("$.email").value("jdoe@example.com"))
                .andExpect(jsonPath("$.role").value("STUDENT"))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": " ",
                                  "email": "not-email",
                                  "password": " ",
                                  "role": null,
                                  "enabled": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/users"))
                .andExpect(jsonPath("$.validationErrors.username").exists())
                .andExpect(jsonPath("$.validationErrors.email").exists())
                .andExpect(jsonPath("$.validationErrors.password").exists())
                .andExpect(jsonPath("$.validationErrors.role").exists());

        verify(userService, never()).create(any());
    }

    @Test
    void createReturns409EnvelopeWhenUsernameAlreadyExists() throws Exception {
        when(userService.create(any(UserRequest.class)))
                .thenThrow(new ConflictException("User already exists: jdoe"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "jdoe",
                                  "email": "jdoe@example.com",
                                  "password": "password123",
                                  "role": "STUDENT",
                                  "enabled": true
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("User already exists: jdoe"))
                .andExpect(jsonPath("$.path").value("/api/v1/users"));
    }

    @Test
    void listUsersReturnsUsers() throws Exception {
        when(userService.findAll()).thenReturn(List.of(
                response(UUID.randomUUID(), "jdoe", "jdoe@example.com", "STUDENT", true),
                response(UUID.randomUUID(), "asmith", "asmith@example.com", "TEACHER", true)));

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("jdoe"))
                .andExpect(jsonPath("$[1].username").value("asmith"));
    }

    @Test
    void getUserReturnsUser() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.findById(id)).thenReturn(
                response(id, "jdoe", "jdoe@example.com", "STUDENT", true));

        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.username").value("jdoe"));
    }

    @Test
    void getUserReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(userService.findById(id))
                .thenThrow(new ResourceNotFoundException("User not found: " + id));

        mockMvc.perform(get("/api/v1/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found: " + id));
    }

    @Test
    void updateReturnsUpdatedUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserResponse response = response(id, "jdoe_updated", "jdoe@example.com", "TEACHER", true);
        when(userService.update(any(UUID.class), any(UserRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/users/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "jdoe_updated",
                                  "email": "jdoe@example.com",
                                  "password": "newpass",
                                  "role": "TEACHER",
                                  "enabled": true
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.username").value("jdoe_updated"))
                .andExpect(jsonPath("$.role").value("TEACHER"));

        verify(userService).update(any(UUID.class), any(UserRequest.class));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();

        mockMvc.perform(delete("/api/v1/users/{id}", id))
                .andExpect(status().isNoContent());

        verify(userService).delete(id);
    }

    @Test
    void deleteReturns404EnvelopeWhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("User not found: " + id))
                .when(userService)
                .delete(any(UUID.class));

        mockMvc.perform(delete("/api/v1/users/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found: " + id));
    }

    private static UserResponse response(UUID id, String username, String email, String role, boolean enabled) {
        return UserResponse.builder()
                .id(id)
                .username(username)
                .email(email)
                .password("password")
                .role(com.schoolmanagement.security.entity.Role.valueOf(role))
                .enabled(enabled)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
