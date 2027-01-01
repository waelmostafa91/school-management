package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.timetable.dto.TimetableEntryRequest;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Timetable endpoints.
 * <ul>
 *   <li>{@code POST /api/v1/timetable-entries} — schedule a lesson</li>
 *   <li>{@code GET /api/v1/timetable-entries} — list all timetable entries</li>
 *   <li>{@code GET /api/v1/timetable-entries/{id}} — get a timetable entry by ID</li>
 *   <li>{@code GET /api/v1/timetables/classes/{classId}} — timetable entries for a class</li>
 *   <li>{@code GET /api/v1/timetables/teachers/{teacherId}} — timetable entries for a teacher</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Timetable", description = "Manage timetable entries and view class and teacher timetables")
public class TimetableEntryController {

    private final TimetableEntryService timetableEntryService;

    @PostMapping("/timetable-entries")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a timetable entry", description =
            "Schedules a lesson by referencing an existing teacher lesson assignment, "
                    + "at a given day (Mon-Fri) and period, within an academic year.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Timetable entry created"),
            @ApiResponse(responseCode = "400", description = "Validation failed",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "404", description = "Class, academic year or teacher lesson assignment not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
            @ApiResponse(responseCode = "409", description = "Class/teacher double-booking or mismatch with assignment",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TimetableEntryResponse create(
            @Valid @RequestBody TimetableEntryRequest request) {
        return timetableEntryService.create(request);
    }

    @GetMapping("/timetable-entries")
    @Operation(summary = "List all timetable entries", description = "Returns all non-soft-deleted timetable entries.")
    @ApiResponse(responseCode = "200", description = "Timetable entries returned")
    public List<TimetableEntryResponse> findAll() {
        return timetableEntryService.findAll();
    }

    @GetMapping("/timetable-entries/{id}")
    @Operation(summary = "Get a timetable entry by ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Timetable entry returned"),
            @ApiResponse(responseCode = "404", description = "Timetable entry not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public TimetableEntryResponse findById(
            @Parameter(description = "Timetable entry ID", required = true) @PathVariable UUID id) {
        return timetableEntryService.findById(id);
    }

    @GetMapping("/timetables/classes/{classId}")
    @Operation(summary = "Get timetable entries for a class",
            description = "Returns all (non-soft-deleted) timetable entries for the given class, " +
                    "optionally filtered by academic year. Each entry carries {@code dayOfWeek} and " +
                    "{@code periodNumber} plus {@code subjectId} and {@code subjectName} derived from " +
                    "the referenced teacher lesson assignment.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Timetable entries returned"),
            @ApiResponse(responseCode = "404", description = "Class not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<TimetableEntryResponse> findByClass(
            @Parameter(description = "Class ID", required = true) @PathVariable UUID classId,
            @Parameter(description = "Academic Year ID (optional filter)") @RequestParam(required = false) UUID academicYearId) {
        return timetableEntryService.findByClassId(classId, academicYearId);
    }

    @GetMapping("/timetables/teachers/{teacherId}")
    @Operation(summary = "Get a teacher's timetable",
            description = "Returns all non-soft-deleted timetable entries where the given teacher " +
                    "teaches, each carrying dayOfWeek and periodNumber, optionally filtered by " +
                    "an Academic Year.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Timetable entries returned"),
            @ApiResponse(responseCode = "404", description = "Teacher not found",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public List<TimetableEntryResponse> getTeacherTimetable(
            @Parameter(description = "Teacher ID", required = true) @PathVariable UUID teacherId,
            @Parameter(description = "Academic Year ID (optional filter)") @RequestParam(required = false) UUID academicYearId) {
        return timetableEntryService.getTeacherTimetable(teacherId, academicYearId);
    }
}
