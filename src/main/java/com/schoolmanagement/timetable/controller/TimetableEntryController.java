package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.common.exception.ApiError;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Timetable endpoints.
 * <ul>
 *   <li>{@code GET /api/v1/timetables/classes/{classId}} — timetable entries for a class</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/timetables")
@RequiredArgsConstructor
@Tag(name = "Timetable", description = "View class timetables")
public class TimetableEntryController {

    private final TimetableEntryService timetableEntryService;

    @GetMapping("/classes/{classId}")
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
}
