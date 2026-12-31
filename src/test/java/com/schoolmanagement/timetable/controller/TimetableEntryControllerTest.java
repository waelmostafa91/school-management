package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
    void getTeacherTimetableReturnsTeacherEntries() throws Exception {
        UUID teacherId = UUID.randomUUID();
        UUID academicYearId = UUID.randomUUID();
        TimetableEntryResponse entry = response(
                UUID.randomUUID(), teacherId, UUID.randomUUID(), academicYearId,
                UUID.randomUUID(), UUID.randomUUID(), "MAT-101", "Mathematics",
                1, 3);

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
                UUID.randomUUID(), teacherId, UUID.randomUUID(), UUID.randomUUID(),
                UUID.randomUUID(), UUID.randomUUID(), "ENG-101", "English",
                2, 1);

        when(timetableEntryService.getTeacherTimetable(teacherId, null))
                .thenReturn(List.of(entry));

        mockMvc.perform(get("/api/v1/timetables/teachers/{teacherId}", teacherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].subjectName").value("English"));
    }

    private static TimetableEntryResponse response(UUID id, UUID teacherId, UUID schoolClassId,
                                                   UUID academicYearId, UUID teacherLessonAssignmentId,
                                                   UUID subjectId, String subjectCode, String subjectName,
                                                   int dayOfWeek, int periodNumber) {
        return TimetableEntryResponse.builder()
                .id(id)
                .teacherId(teacherId)
                .schoolClassId(schoolClassId)
                .academicYearId(academicYearId)
                .teacherLessonAssignmentId(teacherLessonAssignmentId)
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
