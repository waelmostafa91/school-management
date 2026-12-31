package com.schoolmanagement.timetable.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Representation of a timetable entry returned by the teacher timetable view.
 * <p>
 * A flat list entry carrying {@code dayOfWeek} and {@code periodNumber}, enriched
 * with {@code subjectId} and {@code subjectName} derived from the referenced
 * {@link com.schoolmanagement.teaching.entity.TeacherLessonAssignment}.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimetableEntryResponse {

    private UUID id;
    private UUID teacherId;
    private UUID schoolClassId;
    private UUID academicYearId;
    private UUID teacherLessonAssignmentId;
    private int dayOfWeek;
    private int periodNumber;

    private UUID subjectId;
    private String subjectName;

    private Instant createdAt;
    private Instant updatedAt;
    private String createdBy;
    private String updatedBy;
}
