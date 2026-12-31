package com.schoolmanagement.timetable.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a timetable entry returned by the class timetable view.
 * <p>
 * Each entry carries {@code dayOfWeek} and {@code periodNumber} plus
 * {@code subjectId} and {@code subjectName} derived from the referenced
 * {@link com.schoolmanagement.teaching.entity.TeacherLessonAssignment}.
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
    private UUID subjectId;
    private String subjectName;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
