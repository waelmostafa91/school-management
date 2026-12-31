package com.schoolmanagement.teaching.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Payload for creating or updating a teacher lesson assignment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonAssignmentRequest {

    @NotNull(message = "Teacher ID is required")
    private UUID teacherId;

    @NotNull(message = "Subject ID is required")
    private UUID subjectId;

    @NotNull(message = "Class ID is required")
    private UUID schoolClassId;

    @NotNull(message = "Academic Year ID is required")
    private UUID academicYearId;
}
