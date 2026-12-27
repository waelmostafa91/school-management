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

import java.time.LocalDate;

/**
 * Payload for creating or updating a term within an academic year.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 50, message = "Name must be at most 50 characters")
    private String name;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotNull(message = "Order is required")
    @Min(value = 1, message = "Order must be between 1 and 3")
    @Max(value = 3, message = "Order must be between 1 and 3")
    private Integer order;
}
