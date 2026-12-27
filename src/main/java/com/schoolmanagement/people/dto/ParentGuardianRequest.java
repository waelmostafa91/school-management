package com.schoolmanagement.people.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * Payload for creating or updating a ParentGuardian.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParentGuardianRequest {

    private UUID userId;

    @Size(max = 50, message = "Phone must be at most 50 characters")
    private String phone;

    @Size(max = 255, message = "Email must be at most 255 characters")
    private String email;

    @Size(max = 50, message = "Relationship must be at most 50 characters")
    private String relationship;
}
