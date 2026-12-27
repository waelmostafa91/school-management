package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.EnrolmentRequest;
import com.schoolmanagement.people.dto.EnrolmentResponse;
import com.schoolmanagement.people.service.EnrolmentService;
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
 * Enrolment endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/people/enrolments} — create an enrolment</li>
 *   <li>{@code GET /api/v1/people/enrolments} — list all enrolments</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/people/enrolments/{id}} — enrolment by id</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/people/enrolments")
@RequiredArgsConstructor
@Tag(name = "people", description = "Manage students, teachers, parents/guardians and enrolments")
public class EnrolmentController {

    private final EnrolmentService enrolmentService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an enrolment",
            description = "Enrols a student in a class for an academic year. " +
                    "Validates KG1 age requirement (3 years old on October 1).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrolment created"),
            @ApiResponse(responseCode = "400", description = "Validation failed or KG1 age check failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Student, Class, or Academic Year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Student already enrolled in this class and year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EnrolmentResponse create(@Valid @RequestBody EnrolmentRequest request) {
        return enrolmentService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all enrolments", description = "Returns all enrolment records.")
    @ApiResponse(responseCode = "200", description = "Enrolments returned")
    public List<EnrolmentResponse> findAll() {
        return enrolmentService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an enrolment by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrolment returned"),
            @ApiResponse(responseCode = "404", description = "Enrolment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EnrolmentResponse findById(
            @Parameter(description = "Enrolment ID", required = true) @PathVariable UUID id) {
        return enrolmentService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update an enrolment", description = "Updates an enrolment's details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Enrolment updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed or KG1 age check failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Enrolment, Student, Class, or Academic Year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Student already enrolled in this class and year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public EnrolmentResponse update(
            @Parameter(description = "Enrolment ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody EnrolmentRequest request) {
        return enrolmentService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an enrolment", description = "Soft-deletes an enrolment record.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrolment deleted"),
            @ApiResponse(responseCode = "404", description = "Enrolment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Enrolment ID", required = true) @PathVariable UUID id) {
        enrolmentService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
