package com.schoolmanagement.people.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a ParentGuardian returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentGuardianResponse {

    private UUID id;
    private UUID userId;
    private String phone;
    private String email;
    private String relationship;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
