package com.schoolmanagement.academic.controller;

import com.schoolmanagement.academic.dto.SchoolClassRequest;
import com.schoolmanagement.academic.dto.SchoolClassResponse;
import com.schoolmanagement.academic.service.SchoolClassService;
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
 * School class endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/school-classes} — create a class within a grade level and year</li>
 *   <li>{@code GET /api/v1/school-classes} — list all classes</li>
 *   <li>{@code GET /api/v1/grade-levels/{id}/school-classes} — list classes of a grade level</li>
 *   <li>{@code GET /api/v1/academic-years/{id}/school-classes} — list classes of a year</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/school-classes/{id}} — class by id</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Academic Setup", description = "Manage academic years, terms, grade levels and school classes")
public class SchoolClassController {

    private final SchoolClassService schoolClassService;

    @PostMapping("/school-classes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a school class",
            description = "Creates a new school class (for example \"Grade 1-A\") within a grade level and an academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "School class created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Grade level or academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Class name already exists in this grade level and year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SchoolClassResponse create(
            @Valid @RequestBody SchoolClassRequest request) {
        return schoolClassService.create(request);
    }

    @GetMapping("/school-classes")
    @Operation(summary = "List all school classes",
            description = "Returns all school classes, ordered by name.")
    @ApiResponse(responseCode = "200", description = "School classes returned")
    public List<SchoolClassResponse> findAll() {
        return schoolClassService.findAll();
    }

    @GetMapping("/grade-levels/{id}/school-classes")
    @Operation(summary = "List classes of a grade level",
            description = "Returns all school classes belonging to the given grade level, ordered by name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "School classes returned"),
            @ApiResponse(responseCode = "404", description = "Grade level not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<SchoolClassResponse> findAllByGradeLevel(
            @Parameter(description = "Grade level ID", required = true) @PathVariable UUID id) {
        return schoolClassService.findAllByGradeLevelId(id);
    }

    @GetMapping("/academic-years/{id}/school-classes")
    @Operation(summary = "List classes of an academic year",
            description = "Returns all school classes belonging to the given academic year, ordered by name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "School classes returned"),
            @ApiResponse(responseCode = "404", description = "Academic year not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<SchoolClassResponse> findAllByAcademicYear(
            @Parameter(description = "Academic year ID", required = true) @PathVariable UUID id) {
        return schoolClassService.findAllByAcademicYearId(id);
    }

    @GetMapping("/school-classes/{id}")
    @Operation(summary = "Get a school class by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "School class returned"),
            @ApiResponse(responseCode = "404", description = "School class not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SchoolClassResponse findById(
            @Parameter(description = "School class ID", required = true) @PathVariable UUID id) {
        return schoolClassService.findById(id);
    }

    @PutMapping("/school-classes/{id}")
    @Operation(summary = "Update a school class",
            description = "Updates a school class's details including its homeroom teacher.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "School class updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "School class not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Class name already exists in this grade level and year",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SchoolClassResponse update(
            @Parameter(description = "School class ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody SchoolClassRequest request) {
        return schoolClassService.update(id, request);
    }

    @DeleteMapping("/school-classes/{id}")
    @Operation(summary = "Delete a school class",
            description = "Deletes a school class only when no students are enrolled (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "School class deleted"),
            @ApiResponse(responseCode = "404", description = "School class not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "School class ID", required = true) @PathVariable UUID id) {
        schoolClassService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
