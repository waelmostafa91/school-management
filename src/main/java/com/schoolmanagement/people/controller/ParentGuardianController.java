package com.schoolmanagement.people.controller;

import com.schoolmanagement.people.dto.ParentGuardianRequest;
import com.schoolmanagement.people.dto.ParentGuardianResponse;
import com.schoolmanagement.people.service.ParentGuardianService;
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
 * Parent/Guardian endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/people/parents} — create a parent/guardian</li>
 *   <li>{@code GET /api/v1/people/parents} — list all parents/guardians</li>
 *   <li>{@code GET/PUT/DELETE /api/v1/people/parents/{id}} — parent/guardian by id</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/people/parents")
@RequiredArgsConstructor
@Tag(name = "people", description = "Manage students, teachers, parents/guardians and enrolments")
public class ParentGuardianController {

    private final ParentGuardianService parentGuardianService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a parent/guardian", description = "Creates a new parent/guardian record.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Parent/Guardian created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "User not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Parent/Guardian already linked to user",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ParentGuardianResponse create(@Valid @RequestBody ParentGuardianRequest request) {
        return parentGuardianService.create(request);
    }

    @GetMapping
    @Operation(summary = "List all parents/guardians", description = "Returns all parent/guardian records.")
    @ApiResponse(responseCode = "200", description = "Parents/Guardians returned")
    public List<ParentGuardianResponse> findAll() {
        return parentGuardianService.findAll();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a parent/guardian by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Parent/Guardian returned"),
            @ApiResponse(responseCode = "404", description = "Parent/Guardian not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ParentGuardianResponse findById(
            @Parameter(description = "Parent/Guardian ID", required = true) @PathVariable UUID id) {
        return parentGuardianService.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a parent/guardian", description = "Updates a parent/guardian's details.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Parent/Guardian updated"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Parent/Guardian not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Parent/Guardian already linked to user",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ParentGuardianResponse update(
            @Parameter(description = "Parent/Guardian ID", required = true) @PathVariable UUID id,
            @Valid @RequestBody ParentGuardianRequest request) {
        return parentGuardianService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a parent/guardian",
            description = "Soft-deletes a parent/guardian only when not responsible for any students (RESTRICT).")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Parent/Guardian deleted"),
            @ApiResponse(responseCode = "404", description = "Parent/Guardian not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Parent/Guardian has students",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Parent/Guardian ID", required = true) @PathVariable UUID id) {
        parentGuardianService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
