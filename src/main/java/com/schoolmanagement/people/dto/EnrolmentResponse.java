package com.schoolmanagement.people.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Representation of an Enrolment returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EnrolmentResponse {

    private UUID id;
    private UUID studentId;
    private UUID classId;
    private UUID academicYearId;
    private LocalDate enrolledAt;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
