package com.schoolmanagement.people.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Payload for creating or updating an Enrolment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrolmentRequest {

    @NotNull(message = "Student is required")
    private UUID studentId;

    @NotNull(message = "Class is required")
    private UUID classId;

    @NotNull(message = "Academic year is required")
    private UUID academicYearId;

    private LocalDate enrolledAt;
}
