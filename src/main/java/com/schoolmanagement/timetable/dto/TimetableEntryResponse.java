package com.schoolmanagement.timetable.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a timetable entry returned by the API.
 * <p>
 * {@code subjectId} and {@code subjectName} are enriched from the referenced
 * teacher lesson assignment.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableEntryResponse {

    private UUID id;
    private UUID schoolClassId;
    private UUID academicYearId;
    private UUID teacherLessonAssignmentId;
    private UUID teacherId;
    private int dayOfWeek;
    private int periodNumber;

    /** Enriched from the referenced teacher lesson assignment. */
    private UUID subjectId;

    /** Enriched from the referenced teacher lesson assignment. */
    private String subjectName;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
