package com.schoolmanagement.timetable.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Payload for creating a timetable entry.
 * <p>
 * The {@code teacherId} is intentionally absent: it is derived by the service
 * from the referenced {@code teacherLessonAssignmentId}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableEntryRequest {

    @NotNull(message = "Class ID is required")
    private UUID schoolClassId;

    @NotNull(message = "Academic Year ID is required")
    private UUID academicYearId;

    @NotNull(message = "Teacher lesson assignment ID is required")
    private UUID teacherLessonAssignmentId;

    @NotNull(message = "Day of week is required")
    @Min(1)
    @Max(5)
    private Integer dayOfWeek;

    @NotNull(message = "Period number is required")
    @Min(1)
    private Integer periodNumber;
}
