package com.schoolmanagement.timetable.service;

import com.schoolmanagement.common.exception.ResourceNotFoundException;
import com.schoolmanagement.people.entity.Teacher;
import com.schoolmanagement.people.repository.TeacherRepository;
import com.schoolmanagement.subject.entity.Subject;
import com.schoolmanagement.subject.repository.SubjectRepository;
import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import com.schoolmanagement.teaching.repository.TeacherLessonAssignmentRepository;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.entity.TimetableEntry;
import com.schoolmanagement.timetable.mapper.TimetableEntryMapper;
import com.schoolmanagement.timetable.repository.TimetableEntryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TimetableEntryService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final TeacherRepository teacherRepository;
    private final TeacherLessonAssignmentRepository lessonAssignmentRepository;
    private final SubjectRepository subjectRepository;
    private final TimetableEntryMapper timetableEntryMapper;

    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> getTeacherTimetable(UUID teacherId, UUID academicYearId) {
        validateTeacherExists(teacherId);

        List<TimetableEntry> entries = academicYearId != null
                ? timetableEntryRepository.findByTeacherIdAndAcademicYearId(teacherId, academicYearId)
                : timetableEntryRepository.findByTeacherId(teacherId);

        return entries.stream()
                .map(this::toResponse)
                .toList();
    }

    private TimetableEntryResponse toResponse(TimetableEntry entry) {
        TeacherLessonAssignment assignment = lessonAssignmentRepository.findById(
                        entry.getTeacherLessonAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher lesson assignment not found: " + entry.getTeacherLessonAssignmentId()));

        Subject subject = subjectRepository.findById(assignment.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subject not found: " + assignment.getSubjectId()));

        TimetableEntryResponse response = timetableEntryMapper.toResponse(entry);
        response.setSubjectId(assignment.getSubjectId());
        response.setSubjectName(subject.getName());
        return response;
    }

    private void validateTeacherExists(UUID teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found: " + teacherId);
        }
    }
}
