package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.AcademicYearRequest;
import com.schoolmanagement.academic.dto.AcademicYearResponse;
import com.schoolmanagement.academic.service.AcademicYearService;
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
@RequestMapping("/api/v1/academic-years")
@RequiredArgsConstructor
@Tag(name = "Academic Setup", description = "Manage academic years, terms, grade levels and school classes")
public class AcademicYearController {

    private final AcademicYearService academicYearService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create an academic year", description = "Creates a new, inactive academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Academic year created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Academic year name already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public AcademicYearResponse create(@Valid @RequestBody AcademicYearRequest request) {
        return academicYearService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all academic years", description = "Returns all academic years, most recent first.")
    @ApiResponse(responseCode = "200", description = "Academic years returned")
    public List<AcademicYearResponse> findAll() {
        return academicYearService.findAll();
    }

    @GetMapping("/active")
    @Operation(summary = "Get the active academic year", description = "Returns the currently active academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Active academic year returned"),
            @ApiResponse(responseCode = "404", description = "No active academic year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public AcademicYearResponse findActive() {
        return academicYearService.findActive();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get an academic year by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Academic year returned"),
            @ApiResponse(responseCode = "404", description = "Academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public AcademicYearResponse findById(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID id) {
        return academicYearService.findById(id);
    }

    @PutMapping("/{id}/activate")
    @Operation(summary = "Activate an academic year",
            description = "Sets the given academic year as active and deactivates all others atomically.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Academic year activated"),
            @ApiResponse(responseCode = "404", description = "Academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<AcademicYearResponse> activate(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID id) {
        return ResponseEntity.ok(academicYearService.activate(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an academic year",
            description = "Soft-deletes an academic year only when no terms or classes depend on it (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Academic year deleted"),
            @ApiResponse(responseCode = "404", description = "Academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Terms or classes exist for this academic year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID id) {
        academicYearService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
