package com.schoolmanagement.timetable.controller;

import com.schoolmanagement.common.exception.ResourceNotFoundException;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.service.TimetableEntryService;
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
