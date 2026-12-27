package com.schoolmanagement.gradelevel.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a grade level returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GradeLevelResponse {

    private UUID id;
    private String code;
    private String name;
    private Integer level;

    @JsonProperty("isActive")
    private boolean active;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
