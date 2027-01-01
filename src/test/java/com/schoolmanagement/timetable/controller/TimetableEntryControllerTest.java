package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.timetable.dto.TimetableEntryRequest;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TimetableEntryController.class)
@AutoConfigureMockMvc(addFilters = false)
class TimetableEntryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TimetableEntryService timetableEntryService;

    @Test
    void createReturns201WithCreatedEntryIncludingSubjectEnrichment() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();

        TimetableEntryResponse response = response(
                UUID.randomUUID(), classId, yearId, assignmentId, teacherId,
                3, 2, subjectId, "Mathematics");

        when(timetableEntryService.create(any(TimetableEntryRequest.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(classId, yearId, assignmentId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(response.getId().toString()))
                .andExpect(jsonPath("$.schoolClassId").value(classId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.teacherLessonAssignmentId").value(assignmentId.toString()))
                .andExpect(jsonPath("$.teacherId").value(teacherId.toString()))
                .andExpect(jsonPath("$.dayOfWeek").value(3))
                .andExpect(jsonPath("$.periodNumber").value(2))
                .andExpect(jsonPath("$.subjectId").value(subjectId.toString()))
                .andExpect(jsonPath("$.subjectName").value("Mathematics"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenRequestIsInvalid() throws Exception {
        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": null,
                                  "academicYearId": null,
                                  "teacherLessonAssignmentId": null,
                                  "dayOfWeek": null,
                                  "periodNumber": null
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"))
                .andExpect(jsonPath("$.validationErrors.schoolClassId").exists())
                .andExpect(jsonPath("$.validationErrors.academicYearId").exists())
                .andExpect(jsonPath("$.validationErrors.teacherLessonAssignmentId").exists())
                .andExpect(jsonPath("$.validationErrors.dayOfWeek").exists())
                .andExpect(jsonPath("$.validationErrors.periodNumber").exists());

        verify(timetableEntryService, never()).create(any());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenDayOfWeekOutOfRange() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 0,
                                  "periodNumber": 2
                                }
                                """.formatted(classId, yearId, assignmentId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.dayOfWeek").exists());

        verify(timetableEntryService, never()).create(any());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenPeriodNumberNotPositive() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 0
                                }
                                """.formatted(classId, yearId, assignmentId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.periodNumber").exists());

        verify(timetableEntryService, never()).create(any());
    }

    @Test
    void createReturns400ValidationEnvelopeWhenDayOfWeekAboveFive() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 6,
                                  "periodNumber": 2
                                }
                                """.formatted(classId, yearId, assignmentId)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.validationErrors.dayOfWeek").exists());

        verify(timetableEntryService, never()).create(any());
    }

    @Test
    void createReturns404EnvelopeWhenAssignmentNotFound() throws Exception {
        UUID assignmentId = UUID.randomUUID();
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ResourceNotFoundException(
                        "Teacher lesson assignment not found: " + assignmentId));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), assignmentId)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message")
                        .value("Teacher lesson assignment not found: " + assignmentId))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns404EnvelopeWhenClassNotFound() throws Exception {
        UUID classId = UUID.randomUUID();
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ResourceNotFoundException("School class not found: " + classId));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(classId, UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("School class not found: " + classId))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns404EnvelopeWhenAcademicYearNotFound() throws Exception {
        UUID yearId = UUID.randomUUID();
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ResourceNotFoundException("Academic year not found: " + yearId));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), yearId, UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Academic year not found: " + yearId))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns409EnvelopeWhenClassDoesNotMatchAssignment() throws Exception {
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ConflictException(
                        "Class " + UUID.randomUUID()
                                + " does not match the class of teacher lesson assignment " + UUID.randomUUID()));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns409EnvelopeWhenAcademicYearDoesNotMatchAssignment() throws Exception {
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ConflictException(
                        "Academic year " + UUID.randomUUID()
                                + " does not match the academic year of teacher lesson assignment " + UUID.randomUUID()));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns409EnvelopeWhenClassDoubleBooked() throws Exception {
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ConflictException(
                        "Class " + UUID.randomUUID()
                                + " already has a lesson in academic year " + UUID.randomUUID()
                                + " on day 3 period 2"));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns409EnvelopeWhenTeacherDoubleBooked() throws Exception {
        when(timetableEntryService.create(any(TimetableEntryRequest.class)))
                .thenThrow(new ConflictException(
                        "Teacher " + UUID.randomUUID()
                                + " already has a lesson in academic year " + UUID.randomUUID()
                                + " on day 3 period 2"));

        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void createReturns400EnvelopeForMalformedJson() throws Exception {
        mockMvc.perform(post("/api/v1/timetable-entries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Malformed request body"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries"));
    }

    @Test
    void findByClassReturnsEntriesWithSubjectInfo() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();
        TimetableEntryResponse entry = entry(UUID.randomUUID(), classId, yearId, subjectId,
                "Mathematics", 1, 3);

        when(timetableEntryService.findByClassId(classId, null)).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/timetables/classes/{classId}", classId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(entry.getId().toString()))
                .andExpect(jsonPath("$[0].schoolClassId").value(classId.toString()))
                .andExpect(jsonPath("$[0].academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$[0].subjectId").value(subjectId.toString()))
                .andExpect(jsonPath("$[0].subjectName").value("Mathematics"))
                .andExpect(jsonPath("$[0].dayOfWeek").value(1))
                .andExpect(jsonPath("$[0].periodNumber").value(3));
    }

    @Test
    void findByClassFiltersByAcademicYearWhenProvided() throws Exception {
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        when(timetableEntryService.findByClassId(classId, yearId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/timetables/classes/{classId}", classId)
                        .param("academicYearId", yearId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void findByClassReturnsEmptyListWhenClassHasNoEntries() throws Exception {
        UUID classId = UUID.randomUUID();
        when(timetableEntryService.findByClassId(classId, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/timetables/classes/{classId}", classId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void findByClassReturns404WhenClassNotFound() throws Exception {
        UUID classId = UUID.randomUUID();
        when(timetableEntryService.findByClassId(classId, null))
                .thenThrow(new ResourceNotFoundException("Class not found: " + classId));

        mockMvc.perform(get("/api/v1/timetables/classes/{classId}", classId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Class not found: " + classId))
                .andExpect(jsonPath("$.path").value("/api/v1/timetables/classes/" + classId));
    }

    @Test
    void findByClassReturns400ForInvalidUuid() throws Exception {
        mockMvc.perform(get("/api/v1/timetables/classes/not-a-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").value("Invalid value for parameter 'classId'"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetables/classes/not-a-uuid"));
    }

    @Test
    void findAllReturnsAllTimetableEntries() throws Exception {
        TimetableEntryResponse entry = entry(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), "Mathematics", 1, 3);
        when(timetableEntryService.findAll()).thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/timetable-entries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(entry.getId().toString()))
                .andExpect(jsonPath("$[0].schoolClassId").value(entry.getSchoolClassId().toString()))
                .andExpect(jsonPath("$[0].academicYearId").value(entry.getAcademicYearId().toString()))
                .andExpect(jsonPath("$[0].teacherLessonAssignmentId")
                        .value(entry.getTeacherLessonAssignmentId().toString()))
                .andExpect(jsonPath("$[0].teacherId").value(entry.getTeacherId().toString()))
                .andExpect(jsonPath("$[0].subjectId").value(entry.getSubjectId().toString()))
                .andExpect(jsonPath("$[0].subjectName").value(entry.getSubjectName()))
                .andExpect(jsonPath("$[0].dayOfWeek").value(entry.getDayOfWeek()))
                .andExpect(jsonPath("$[0].periodNumber").value(entry.getPeriodNumber()))
                .andExpect(jsonPath("$[0].createdAt").exists())
                .andExpect(jsonPath("$[0].updatedAt").exists());
    }

    @Test
    void findByIdReturnsTimetableEntry() throws Exception {
        UUID id = UUID.randomUUID();
        TimetableEntryResponse entry = entry(id, UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), "Mathematics", 1, 3);
        when(timetableEntryService.findById(id)).thenReturn(entry);

        mockMvc.perform(get("/api/v1/timetable-entries/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.schoolClassId").value(entry.getSchoolClassId().toString()))
                .andExpect(jsonPath("$.subjectName").value(entry.getSubjectName()));
    }

    @Test
    void findByIdReturns404WhenNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(timetableEntryService.findById(id))
                .thenThrow(new ResourceNotFoundException("Timetable entry not found: " + id));

        mockMvc.perform(get("/api/v1/timetable-entries/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Timetable entry not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries/" + id));
    }

    @Test
    void updateReturns200WithMovedEntry() throws Exception {
        UUID id = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();
        UUID subjectId = UUID.randomUUID();

        TimetableEntryResponse response = response(id, classId, yearId, assignmentId, teacherId,
                3, 2, subjectId, "Mathematics");

        when(timetableEntryService.update(eq(id), any(TimetableEntryRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/timetable-entries/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(classId, yearId, assignmentId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id.toString()))
                .andExpect(jsonPath("$.schoolClassId").value(classId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.teacherLessonAssignmentId").value(assignmentId.toString()))
                .andExpect(jsonPath("$.teacherId").value(teacherId.toString()))
                .andExpect(jsonPath("$.dayOfWeek").value(3))
                .andExpect(jsonPath("$.periodNumber").value(2))
                .andExpect(jsonPath("$.subjectId").value(subjectId.toString()))
                .andExpect(jsonPath("$.subjectName").value("Mathematics"));
    }

    @Test
    void updateIgnoresImmutableFieldsAndKeepsOriginalValues() throws Exception {
        UUID id = UUID.randomUUID();
        UUID classId = UUID.randomUUID();
        UUID yearId = UUID.randomUUID();
        UUID assignmentId = UUID.randomUUID();
        UUID teacherId = UUID.randomUUID();

        // Entry currently on day 1 period 3; request tries to change day/period and
        // also sends (ignored) immutable fields pointing at different values.
        TimetableEntryResponse response = response(id, classId, yearId, assignmentId, teacherId,
                4, 5, UUID.randomUUID(), "Physics");

        when(timetableEntryService.update(eq(id), any(TimetableEntryRequest.class))).thenReturn(response);

        mockMvc.perform(put("/api/v1/timetable-entries/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 4,
                                  "periodNumber": 5
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.schoolClassId").value(classId.toString()))
                .andExpect(jsonPath("$.academicYearId").value(yearId.toString()))
                .andExpect(jsonPath("$.teacherLessonAssignmentId").value(assignmentId.toString()))
                .andExpect(jsonPath("$.teacherId").value(teacherId.toString()))
                .andExpect(jsonPath("$.dayOfWeek").value(4))
                .andExpect(jsonPath("$.periodNumber").value(5));
    }

    @Test
    void updateReturns409WhenTargetSlotIsClashed() throws Exception {
        UUID id = UUID.randomUUID();
        when(timetableEntryService.update(eq(id), any(TimetableEntryRequest.class)))
                .thenThrow(new ConflictException(
                        "Class " + UUID.randomUUID()
                                + " already has a lesson in academic year " + UUID.randomUUID()
                                + " on day 3 period 2"));

        mockMvc.perform(put("/api/v1/timetable-entries/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries/" + id));
    }

    @Test
    void updateReturns404WhenEntryNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        when(timetableEntryService.update(eq(id), any(TimetableEntryRequest.class)))
                .thenThrow(new ResourceNotFoundException("Timetable entry not found: " + id));

        mockMvc.perform(put("/api/v1/timetable-entries/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "schoolClassId": "%s",
                                  "academicYearId": "%s",
                                  "teacherLessonAssignmentId": "%s",
                                  "dayOfWeek": 3,
                                  "periodNumber": 2
                                }
                                """.formatted(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Timetable entry not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries/" + id));
    }

    @Test
    void deleteReturns204() throws Exception {
        UUID id = UUID.randomUUID();
        doNothing().when(timetableEntryService).delete(id);

        mockMvc.perform(delete("/api/v1/timetable-entries/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteReturns404WhenEntryNotFound() throws Exception {
        UUID id = UUID.randomUUID();
        doThrow(new ResourceNotFoundException("Timetable entry not found: " + id))
                .when(timetableEntryService).delete(id);

        mockMvc.perform(delete("/api/v1/timetable-entries/{id}", id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Timetable entry not found: " + id))
                .andExpect(jsonPath("$.path").value("/api/v1/timetable-entries/" + id));
    }

    @Test
    void getTeacherTimetableReturnsTeacherEntries() throws Exception {
        UUID teacherId = UUID.randomUUID();
        UUID academicYearId = UUID.randomUUID();
        TimetableEntryResponse entry = response(
                UUID.randomUUID(), UUID.randomUUID(), academicYearId,
                UUID.randomUUID(), teacherId, 1, 3,
                UUID.randomUUID(), "Mathematics");

        when(timetableEntryService.getTeacherTimetable(teacherId, academicYearId))
                .thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/timetables/teachers/{teacherId}", teacherId)
                        .param("academicYearId", academicYearId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(entry.getId().toString()))
                .andExpect(jsonPath("$[0].teacherId").value(teacherId.toString()))
                .andExpect(jsonPath("$[0].dayOfWeek").value(1))
                .andExpect(jsonPath("$[0].periodNumber").value(3))
                .andExpect(jsonPath("$[0].subjectId").value(entry.getSubjectId().toString()))
                .andExpect(jsonPath("$[0].subjectName").value("Mathematics"));
    }

    @Test
    void getTeacherTimetableReturnsEmptyListWhenTeacherHasNoEntries() throws Exception {
        UUID teacherId = UUID.randomUUID();

        when(timetableEntryService.getTeacherTimetable(teacherId, null))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/timetables/teachers/{teacherId}", teacherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void getTeacherTimetableReturns404WhenTeacherDoesNotExist() throws Exception {
        UUID teacherId = UUID.randomUUID();

        when(timetableEntryService.getTeacherTimetable(teacherId, null))
                .thenThrow(new ResourceNotFoundException("Teacher not found: " + teacherId));

        mockMvc.perform(get("/api/v1/timetables/teachers/{teacherId}", teacherId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Teacher not found: " + teacherId));
    }

    @Test
    void getTeacherTimetableWithoutAcademicYearFilterReturnsAllEntries() throws Exception {
        UUID teacherId = UUID.randomUUID();
        TimetableEntryResponse entry = response(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), teacherId, 2, 1,
                UUID.randomUUID(), "English");

        when(timetableEntryService.getTeacherTimetable(teacherId, null))
                .thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/timetables/teachers/{teacherId}", teacherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subjectName").value("English"));
    }

    private static TimetableEntryResponse response(UUID id, UUID schoolClassId, UUID academicYearId,
                                                   UUID teacherLessonAssignmentId, UUID teacherId,
                                                   int dayOfWeek, int periodNumber,
                                                   UUID subjectId, String subjectName) {
        return TimetableEntryResponse.builder()
                .id(id)
                .schoolClassId(schoolClassId)
                .academicYearId(academicYearId)
                .teacherLessonAssignmentId(teacherLessonAssignmentId)
                .teacherId(teacherId)
                .dayOfWeek(dayOfWeek)
                .periodNumber(periodNumber)
                .subjectId(subjectId)
                .subjectName(subjectName)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }

    private static TimetableEntryResponse entry(UUID id, UUID schoolClassId, UUID academicYearId,
                                                UUID subjectId, String subjectName, int dayOfWeek,
                                                int periodNumber) {
        return TimetableEntryResponse.builder()
                .id(id)
                .schoolClassId(schoolClassId)
                .academicYearId(academicYearId)
                .teacherLessonAssignmentId(UUID.randomUUID())
                .teacherId(UUID.randomUUID())
                .dayOfWeek(dayOfWeek)
                .periodNumber(periodNumber)
                .subjectId(subjectId)
                .subjectName(subjectName)
                .createdAt(Instant.parse("2026-08-01T10:00:00Z"))
                .updatedAt(Instant.parse("2026-08-01T10:00:00Z"))
                .createdBy("system")
                .updatedBy("system")
                .build();
    }
}
