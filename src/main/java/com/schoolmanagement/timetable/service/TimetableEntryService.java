package com.schoolmanagement.timetable.service;

import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import com.schoolmanagement.subject.entity.Subject;
import com.schoolmanagement.subject.repository.SubjectRepository;
import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.entity.TimetableEntry;
import com.schoolmanagement.timetable.mapper.TimetableEntryMapper;
import com.schoolmanagement.timetable.repository.TimetableEntryRepository;
import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import com.schoolmanagement.teaching.repository.TeacherLessonAssignmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Business logic for viewing class timetables.
 * <p>
 * Entries are soft-delete aware ({@code deleted_at is null}) via the
 * {@link com.schoolmanagement.timetable.entity.TimetableEntry} entity level
 * {@code @SQLRestriction}, so queries only ever return non-soft-deleted rows.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TimetableEntryService {

    private final SchoolClassRepository schoolClassRepository;
    private final TimetableEntryRepository timetableEntryRepository;
    private final TeacherLessonAssignmentRepository lessonAssignmentRepository;
    private final SubjectRepository subjectRepository;
    private final TimetableEntryMapper timetableEntryMapper;

    /**
     * Returns all timetable entries for the given class, optionally filtered by
     * academic year. Each entry is enriched with {@code subjectId} and
     * {@code subjectName} from the referenced teacher lesson assignment.
     *
     * @throws ResourceNotFoundException when the class does not exist
     */
    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> findByClassId(UUID classId, UUID academicYearId) {
        validateClassExists(classId);

        List<TimetableEntry> entries;
        if (academicYearId != null) {
            entries = timetableEntryRepository.findBySchoolClassIdAndAcademicYearId(classId, academicYearId);
        } else {
            entries = timetableEntryRepository.findBySchoolClassId(classId);
        }

        return entries.stream()
                .map(this::toResponseWithSubject)
                .toList();
    }

    private TimetableEntryResponse toResponseWithSubject(TimetableEntry entry) {
        TimetableEntryResponse response = timetableEntryMapper.toResponse(entry);

        TeacherLessonAssignment assignment = lessonAssignmentRepository.findById(
                        entry.getTeacherLessonAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher lesson assignment not found: " + entry.getTeacherLessonAssignmentId()));
        UUID subjectId = assignment.getSubjectId();

        String subjectName = subjectRepository.findById(subjectId)
                .map(Subject::getName)
                .orElse(null);

        response.setSubjectId(subjectId);
        response.setSubjectName(subjectName);
        return response;
    }

    private void validateClassExists(UUID classId) {
        if (!schoolClassRepository.existsById(classId)) {
            throw new ResourceNotFoundException("Class not found: " + classId);
        }
    }
}
