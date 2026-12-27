package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.StudentRequest;
import com.schoolmanagement.people.dto.StudentResponse;
import com.schoolmanagement.people.service.StudentService;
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
 * Student endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/people/students} — create a student</li>
 *   <li>{@code GET /api/v1/people/students} — list all students</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/people/students/{id}} — student by id</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/people/students")
@RequiredArgsConstructor
@Tag(name = "people", description = "Manage students, teachers, parents/guardians and enrolments")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a student", description = "Creates a new student record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Parent/Guardian or User not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Student already linked to user",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public StudentResponse create(@Valid @RequestBody StudentRequest request) {
        return studentService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all students", description = "Returns all student records.")
    @ApiResponse(responseCode = "200", description = "Students returned")
    public List<StudentResponse> findAll() {
        return studentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a student by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student returned"),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public StudentResponse findById(
            @Parameter(description = "Student ID", required = true) @PathVariable UUID id) {
        return studentService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a student", description = "Updates a student's details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Student already linked to user",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public StudentResponse update(
            @Parameter(description = "Student ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody StudentRequest request) {
        return studentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a student",
            description = "Soft-deletes a student only when not enrolled in any class (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student deleted"),
            @ApiResponse(responseCode = "404", description = "Student not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Student has enrolments",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Student ID", required = true) @PathVariable UUID id) {
        studentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
