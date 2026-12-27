package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.TeacherRequest;
import com.schoolmanagement.people.dto.TeacherResponse;
import com.schoolmanagement.people.service.TeacherService;
import com.schoolmanagement.common.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Teacher endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/people/teachers} — create a teacher</li>
 *   <li>{@code GET /api/v1/people/teachers} — list all teachers</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/people/teachers/{id}} — teacher by id</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/people/teachers")
@RequiredArgsConstructor
@Tag(name = "people", description = "Manage students, teachers, parents/guardians and enrolments")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a teacher", description = "Creates a new teacher record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Teacher created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Teacher already linked to user or employee ID exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherResponse create(@Valid @RequestBody TeacherRequest request) {
        return teacherService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all teachers", description = "Returns all teacher records.")
    @ApiResponse(responseCode = "200", description = "Teachers returned")
    public List<TeacherResponse> findAll() {
        return teacherService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a teacher by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Teacher returned"),
            @ApiResponse(responseCode = "404", description = "Teacher not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherResponse findById(
            @Parameter(description = "Teacher ID", required = true) @PathVariable UUID id) {
        return teacherService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a teacher", description = "Updates a teacher's details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Teacher updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Teacher not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Teacher already linked to user or employee ID exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherResponse update(
            @Parameter(description = "Teacher ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody TeacherRequest request) {
        return teacherService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a teacher",
            description = "Soft-deletes a teacher only when not assigned as homeroom teacher (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Teacher deleted"),
            @ApiResponse(responseCode = "404", description = "Teacher not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Teacher is homeroom teacher of a class",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Teacher ID", required = true) @PathVariable UUID id) {
        teacherService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
