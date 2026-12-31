package com.schoolmanagement.teaching.controller;

import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentRequest;
import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentResponse;
import com.schoolmanagement.teaching.service.TeacherLessonAssignmentService;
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

@RestController
@RequestMapping("/api/v1/teacher-lesson-assignments")
@RequiredArgsConstructor
@Tag(name = "Teaching", description = "Manage subjects and teacher lesson assignments")
public class TeacherLessonAssignmentController {

    private final TeacherLessonAssignmentService assignmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a teacher lesson assignment", description =
            "Assigns a teacher to teach a subject to a class for an academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Assignment created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Assignment already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherLessonAssignmentResponse create(
            @Valid @RequestBody TeacherLessonAssignmentRequest request) {
        return assignmentService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all teacher lesson assignments", description =
            "Returns all teacher lesson assignments (a teacher's timetable).")
    @ApiResponse(responseCode = "200", description = "Assignments returned")
    public List<TeacherLessonAssignmentResponse> findAll() {
        return assignmentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a teacher lesson assignment by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assignment returned"),
            @ApiResponse(responseCode = "404", description = "Assignment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherLessonAssignmentResponse findById(
            @Parameter(description = "Assignment ID", required = true) @PathVariable UUID id) {
        return assignmentService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a teacher lesson assignment", description =
            "Updates a teacher lesson assignment's teacher, subject, class or year.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Assignment updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Assignment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Assignment already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TeacherLessonAssignmentResponse update(
            @Parameter(description = "Assignment ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody TeacherLessonAssignmentRequest request) {
        return assignmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a teacher lesson assignment", description =
            "Soft-deletes a teacher lesson assignment.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Assignment deleted"),
            @ApiResponse(responseCode = "404", description = "Assignment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Assignment ID", required = true) @PathVariable UUID id) {
        assignmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
