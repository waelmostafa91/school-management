package com.schoolmanagement.teaching.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a teacher lesson assignment returned by the API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TeacherLessonAssignmentResponse {

    private UUID id;
    private UUID teacherId;
    private UUID subjectId;
    private UUID schoolClassId;
    private UUID academicYearId;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
