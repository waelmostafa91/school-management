package com.schoolmanagement.people.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

/**
 * Payload for creating or updating a Teacher.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherRequest {

    private UUID userId;

    @Size(max = 50, message = "Employee ID must be at most 50 characters")
    private String employeeId;

    private LocalDate hireDate;
}
