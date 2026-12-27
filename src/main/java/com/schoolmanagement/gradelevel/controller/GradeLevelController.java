package com.schoolmanagement.gradelevel.controller;

import com.schoolmanagement.gradelevel.dto.GradeLevelRequest;
import com.schoolmanagement.gradelevel.dto.GradeLevelResponse;
import com.schoolmanagement.gradelevel.service.GradeLevelService;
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
@RequestMapping("/api/v1/grade-levels")
@RequiredArgsConstructor
@Tag(name = "Academic Setup", description = "Manage academic years, terms, grade levels and school classes")
public class GradeLevelController {

    private final GradeLevelService gradeLevelService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a grade level", description = "Creates a new grade level.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Grade level created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Grade level code already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public GradeLevelResponse create(@Valid @RequestBody GradeLevelRequest request) {
        return gradeLevelService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all grade levels", description = "Returns all grade levels ordered by level sequence.")
    @ApiResponse(responseCode = "200", description = "Grade levels returned")
    public List<GradeLevelResponse> findAll() {
        return gradeLevelService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a grade level by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade level returned"),
            @ApiResponse(responseCode = "404", description = "Grade level not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public GradeLevelResponse findById(
            @Parameter(description = "Grade level ID", required = true) @PathVariable UUID id) {
        return gradeLevelService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a grade level", description = "Updates a grade level's code or name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade level updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Grade level not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Grade level code already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public GradeLevelResponse update(
            @Parameter(description = "Grade level ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody GradeLevelRequest request) {
        return gradeLevelService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a grade level",
            description = "Deletes a grade level only when no school classes depend on it (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Grade level deleted"),
            @ApiResponse(responseCode = "404", description = "Grade level not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Grade level ID", required = true) @PathVariable UUID id) {
        gradeLevelService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
