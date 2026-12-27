package com.schoolmanagement.academic.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Payload for creating or updating a school class within a grade level and an
 * academic year.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SchoolClassRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must be at most 50 characters")
    private String name;

    @NotNull(message = "Grade level is required")
    private UUID gradeLevelId;

    @NotNull(message = "Academic year is required")
    private UUID academicYearId;

    private UUID homeroomTeacherId;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 999, message = "Capacity must be at most 999")
    private Integer capacity;
}
