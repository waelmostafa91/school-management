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
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Teacher timetable view.
 * <ul>
 *   <li>{@code GET /api/v1/timetables/teachers/{teacherId}} — list a teacher's timetable
 *   entries within an academic year (optional).</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Timetable", description = "Manage timetable entries and views")
public class TimetableEntryController {

    private final TimetableEntryService timetableEntryService;

    @GetMapping("/timetables/teachers/{teacherId}")
    @Operation(summary = "Get a teacher's timetable",
            description = "Returns all non-soft-deleted timetable entries where the given teacher "
                    + "teaches, each carrying dayOfWeek and periodNumber, optionally filtered by "
                    + "an Academic Year.")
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
