package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.TermRequest;
import com.schoolmanagement.academic.dto.TermResponse;
import com.schoolmanagement.academic.service.TermService;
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
 * Term endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/academic-years/{yearId}/terms} — create a term scoped to a year</li>
 *   <li>{@code GET /api/v1/academic-years/{yearId}/terms} — list terms of a year</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/terms/{id}} — term by id (the term carries its academic year)</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Academic Setup", description = "Manage academic years, terms, grade levels and school classes")
public class TermController {

    private final TermService termService;

    @PostMapping("/academic-years/{yearId}/terms")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a term within an academic year",
            description = "Creates a new term (Term 1, Term 2 or Term 3) scoped to the given academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Term created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Term name already exists in this academic year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TermResponse create(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID yearId,
            @Valid @RequestBody TermRequest request) {
        return termService.create(yearId, request);
    }

    @GetMapping("/academic-years/{yearId}/terms")
    @Operation(summary = "List all terms of an academic year",
            description = "Returns all terms belonging to the given academic year, ordered by term position.")
    @ApiResponse(responseCode = "200", description = "Terms returned")
    public List<TermResponse> findAllByAcademicYear(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID yearId) {
        return termService.findAllByAcademicYearId(yearId);
    }

    @GetMapping("/terms/{id}")
    @Operation(summary = "Get a term by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Term returned"),
            @ApiResponse(responseCode = "404", description = "Term not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TermResponse findById(
            @Parameter(description = "Term ID", required = true) @PathVariable UUID id) {
        return termService.findById(id);
    }

    @PutMapping("/terms/{id}")
    @Operation(summary = "Update a term", description = "Updates a term's name, dates, or order.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Term updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Term not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Term name already exists in this academic year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TermResponse update(
            @Parameter(description = "Term ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody TermRequest request) {
        return termService.update(id, request);
    }

    @DeleteMapping("/terms/{id}")
    @Operation(summary = "Delete a term",
            description = "Deletes a term only when no exams or attendance depend on it (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Term deleted"),
            @ApiResponse(responseCode = "404", description = "Term not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Term ID", required = true) @PathVariable UUID id) {
        termService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
