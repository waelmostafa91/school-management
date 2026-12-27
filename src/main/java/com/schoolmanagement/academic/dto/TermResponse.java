package com.schoolmanagement.academic.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Representation of a term returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TermResponse {

    private UUID id;
    private UUID academicYearId;
    private String name;
    private LocalDate startDate;
    private LocalDate endDate;
    private int order;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
