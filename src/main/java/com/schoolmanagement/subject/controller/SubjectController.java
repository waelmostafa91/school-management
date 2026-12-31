package com.schoolmanagement.subject.controller;

import com.schoolmanagement.subject.dto.SubjectRequest;
import com.schoolmanagement.subject.dto.SubjectResponse;
import com.schoolmanagement.subject.service.SubjectService;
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
@RequestMapping("/api/v1/subjects")
@RequiredArgsConstructor
@Tag(name = "Teaching", description = "Manage subjects and teacher lesson assignments")
public class SubjectController {

    private final SubjectService subjectService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a subject", description = "Creates a new teachable subject.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Subject created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Subject code already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SubjectResponse create(@Valid @RequestBody SubjectRequest request) {
        return subjectService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all subjects", description = "Returns all subjects.")
    @ApiResponse(responseCode = "200", description = "Subjects returned")
    public List<SubjectResponse> findAll() {
        return subjectService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a subject by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subject returned"),
            @ApiResponse(responseCode = "404", description = "Subject not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SubjectResponse findById(
            @Parameter(description = "Subject ID", required = true) @PathVariable UUID id) {
        return subjectService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a subject", description = "Updates a subject's code or name.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Subject updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Subject not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Subject code already exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public SubjectResponse update(
            @Parameter(description = "Subject ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody SubjectRequest request) {
        return subjectService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a subject", description = "Soft-deletes a subject.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Subject deleted"),
            @ApiResponse(responseCode = "404", description = "Subject not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Subject ID", required = true) @PathVariable UUID id) {
        subjectService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
