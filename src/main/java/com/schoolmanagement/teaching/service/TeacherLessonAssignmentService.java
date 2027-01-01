package com.schoolmanagement.teaching.service;

import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentRequest;
import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentResponse;
import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import com.schoolmanagement.teaching.mapper.TeacherLessonAssignmentMapper;
import com.schoolmanagement.teaching.repository.TeacherLessonAssignmentRepository;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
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
public class TeacherLessonAssignmentService {

    private final TeacherLessonAssignmentRepository assignmentRepository;
    private final TeacherLessonAssignmentMapper assignmentMapper;
    private final TimetableEntryRepository timetableEntryRepository;

    @Transactional
    public TeacherLessonAssignmentResponse create(TeacherLessonAssignmentRequest request) {
        if (assignmentRepository.existsByTeacherIdAndSubjectIdAndSchoolClassIdAndAcademicYearId(
                request.getTeacherId(), request.getSubjectId(),
                request.getSchoolClassId(), request.getAcademicYearId())) {
            throw new ConflictException(
                    "Teacher lesson assignment already exists for this teacher, subject, class and year");
        }

        TeacherLessonAssignment entity = assignmentMapper.toEntity(request);
        TeacherLessonAssignment saved = assignmentRepository.save(entity);
        log.info("Created teacher lesson assignment {} with id {}", saved.getId(), saved.getId());
        return assignmentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TeacherLessonAssignmentResponse> findAll() {
        return assignmentRepository.findAll()
                .stream()
                .map(assignmentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TeacherLessonAssignmentResponse findById(UUID id) {
        return assignmentMapper.toResponse(getEntity(id));
    }

    @Transactional
    public TeacherLessonAssignmentResponse update(UUID id, TeacherLessonAssignmentRequest request) {
        TeacherLessonAssignment entity = getEntity(id);

        if (!entity.getTeacherId().equals(request.getTeacherId())
                || !entity.getSubjectId().equals(request.getSubjectId())
                || !entity.getSchoolClassId().equals(request.getSchoolClassId())
                || !entity.getAcademicYearId().equals(request.getAcademicYearId())
                && assignmentRepository.existsByTeacherIdAndSubjectIdAndSchoolClassIdAndAcademicYearId(
                request.getTeacherId(), request.getSubjectId(),
                request.getSchoolClassId(), request.getAcademicYearId())) {
            throw new ConflictException(
                    "Teacher lesson assignment already exists for this teacher, subject, class and year");
        }

        entity.setTeacherId(request.getTeacherId());
        entity.setSubjectId(request.getSubjectId());
        entity.setSchoolClassId(request.getSchoolClassId());
        entity.setAcademicYearId(request.getAcademicYearId());

        TeacherLessonAssignment saved = assignmentRepository.save(entity);
        log.info("Updated teacher lesson assignment {} with id {}", saved.getId(), saved.getId());
        return assignmentMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        TeacherLessonAssignment entity = getEntity(id);
        // An assignment that has timetable entries cannot be soft-deleted:
        // the entries reference it and would dangle.
        if (timetableEntryRepository.existsByTeacherLessonAssignmentId(id)) {
            throw new ConflictException(
                    "Cannot delete teacher lesson assignment " + id
                            + " because timetable entries are scheduled for it");
        }
        entity.markDeleted();
        assignmentRepository.save(entity);
        log.info("Deleted (soft) teacher lesson assignment {} with id {}", entity.getId(), entity.getId());
    }

    private TeacherLessonAssignment getEntity(UUID id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher lesson assignment not found: " + id));
    }
}
