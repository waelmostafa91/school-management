package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.timetable.dto.TimetableEntryRequest;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
import com.schoolmanagement.common.exception.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Schedules lessons onto a class timetable within an academic year.
 */
@RestController
@RequestMapping("/api/v1/timetable-entries")
@RequiredArgsConstructor
@Tag(name = "Timetable", description = "Manage timetable entries")
public class TimetableEntryController {

    private final TimetableEntryService timetableEntryService;

    @PostMapping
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
}
