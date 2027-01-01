package com.schoolmanagement.timetable.service;

import com.schoolmanagement.academic.repository.AcademicYearRepository;
import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import com.schoolmanagement.people.repository.TeacherRepository;
import com.schoolmanagement.subject.entity.Subject;
import com.schoolmanagement.subject.repository.SubjectRepository;
import com.schoolmanagement.timetable.dto.TimetableEntryRequest;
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
 * Business logic for timetable entries.
 * <p>
 * Schedules lessons onto a class timetable within an academic year, validates
 * that the referenced class, academic year and teacher lesson assignment exist
 * and are consistent with each other, then performs clash checks (class slot
 * and teacher slot) before persisting. Also provides class and teacher
 * timetable views.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TimetableEntryService {

    private final TimetableEntryRepository timetableEntryRepository;
    private final TimetableEntryMapper timetableEntryMapper;
    private final TeacherLessonAssignmentRepository assignmentRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final AcademicYearRepository academicYearRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;

    /**
     * Creates a timetable entry for the given request.
     * <p>
     * Validates the referenced assignment exists and is not soft-deleted,
     * validates class/year/teacher consistency with the assignment, checks
     * for class and teacher double-booking, denormalises teacherId onto the
     * entry, and enriches the response with subject details.
     */
    @Transactional
    public TimetableEntryResponse create(TimetableEntryRequest request) {
        // 1. The referenced teacher lesson assignment must exist and not be soft-deleted.
        var assignment = assignmentRepository.findById(request.getTeacherLessonAssignmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher lesson assignment not found: " + request.getTeacherLessonAssignmentId()));

        // 2. The referenced class, academic year and teacher must exist and not be soft-deleted.
        var schoolClass = schoolClassRepository.findById(request.getSchoolClassId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "School class not found: " + request.getSchoolClassId()));
        var academicYear = academicYearRepository.findById(request.getAcademicYearId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Academic year not found: " + request.getAcademicYearId()));
        var teacher = teacherRepository.findById(assignment.getTeacherId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Teacher not found: " + assignment.getTeacherId()));

        // 3. The request's class, year and (derived) teacher must match the assignment.
        if (!assignment.getSchoolClassId().equals(request.getSchoolClassId())) {
            throw new ConflictException(
                    "Class " + request.getSchoolClassId()
                            + " does not match the class of teacher lesson assignment "
                            + request.getTeacherLessonAssignmentId());
        }
        if (!assignment.getAcademicYearId().equals(request.getAcademicYearId())) {
            throw new ConflictException(
                    "Academic year " + request.getAcademicYearId()
                            + " does not match the academic year of teacher lesson assignment "
                            + request.getTeacherLessonAssignmentId());
        }
        // The teacher is derived from the assignment, so it is consistent by construction.

        UUID teacherId = assignment.getTeacherId();

        // 4. Clash checks: no double-booking of the class or teacher in the same slot.
        checkClashes(request.getSchoolClassId(), request.getAcademicYearId(), teacherId,
                request.getDayOfWeek(), request.getPeriodNumber(), null);

        // 5. Persist: denormalise teacherId onto the entry from the assignment.
        TimetableEntry entity = timetableEntryMapper.toEntity(request);
        entity.setTeacherId(teacherId);
        TimetableEntry saved = timetableEntryRepository.save(entity);
        log.info("Created timetable entry {} on day {} period {}", saved.getId(),
                saved.getDayOfWeek(), saved.getPeriodNumber());

        // 6. Enrich the response with subject details from the assignment.
        var subject = subjectRepository.findById(assignment.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subject not found: " + assignment.getSubjectId()));
        TimetableEntryResponse response = timetableEntryMapper.toResponse(saved);
        response.setSubjectId(subject.getId());
        response.setSubjectName(subject.getName());
        return response;
    }

    /**
     * Returns all non-soft-deleted timetable entries.
     */
    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> findAll() {
        return timetableEntryRepository.findAll().stream()
                .map(this::toResponseWithSubject)
                .toList();
    }

    /**
     * Returns the timetable entry with the given ID, or throws {@link ResourceNotFoundException}
     * (mapped to HTTP 404) when it does not exist or is soft-deleted.
     */
    @Transactional(readOnly = true)
    public TimetableEntryResponse findById(UUID id) {
        return timetableEntryRepository.findById(id)
                .map(this::toResponseWithSubject)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: " + id));
    }

    /**
     * Moves the timetable entry with the given ID to the day and period in the
     * request. Only {@code dayOfWeek} and {@code periodNumber} are mutable;
     * {@code schoolClassId}, {@code academicYearId} and {@code teacherLessonAssignmentId}
     * are immutable after creation and are ignored. Clash validation is re-run
     * excluding the entry itself, so moving a lesson to its own current slot is
     * not a false clash.
     *
     * @throws ResourceNotFoundException when the entry does not exist or is soft-deleted
     * @throws ConflictException when the moved slot conflicts with another class's
     *         or teacher's lesson in the same academic year, day and period
     */
    @Transactional
    public TimetableEntryResponse update(UUID id, TimetableEntryRequest request) {
        // 1. The entry must exist and not be soft-deleted.
        TimetableEntry existing = timetableEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: " + id));

        // 2. Only dayOfWeek and periodNumber are mutable. The class, academic year
        //    and teacher are taken from the existing entry; the request's immutable
        //    fields (schoolClassId, academicYearId, teacherLessonAssignmentId) are ignored.
        UUID schoolClassId = existing.getSchoolClassId();
        UUID academicYearId = existing.getAcademicYearId();
        UUID teacherId = existing.getTeacherId();

        // 3. Clash checks excluding the entry being updated.
        checkClashes(schoolClassId, academicYearId, teacherId,
                request.getDayOfWeek(), request.getPeriodNumber(), id);

        // 4. Mutate only dayOfWeek and periodNumber.
        existing.setDayOfWeek(request.getDayOfWeek());
        existing.setPeriodNumber(request.getPeriodNumber());
        TimetableEntry saved = timetableEntryRepository.save(existing);
        log.info("Moved timetable entry {} to day {} period {}", saved.getId(),
                saved.getDayOfWeek(), saved.getPeriodNumber());

        // 5. Enrich the response with subject details.
        return toResponseWithSubject(saved);
    }

    /**
     * Soft-deletes the timetable entry with the given ID ({@code markDeleted()} +
     * {@code save()}). Soft-deleted entries are hidden from list and timetable views
     * and do not occupy a slot during clash validation.
     *
     * @throws ResourceNotFoundException when the entry does not exist or is soft-deleted
     */
    @Transactional
    public void delete(UUID id) {
        TimetableEntry existing = timetableEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Timetable entry not found: " + id));
        existing.markDeleted();
        timetableEntryRepository.save(existing);
        log.info("Soft-deleted timetable entry {}", id);
    }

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

    /**
     * Returns all timetable entries where the given teacher teaches, optionally
     * filtered by academic year. Each entry is enriched with {@code subjectId}
     * and {@code subjectName} from the referenced teacher lesson assignment.
     *
     * @throws ResourceNotFoundException when the teacher does not exist
     */
    @Transactional(readOnly = true)
    public List<TimetableEntryResponse> getTeacherTimetable(UUID teacherId, UUID academicYearId) {
        validateTeacherExists(teacherId);

        List<TimetableEntry> entries = academicYearId != null
                ? timetableEntryRepository.findByTeacherIdAndAcademicYearId(teacherId, academicYearId)
                : timetableEntryRepository.findByTeacherId(teacherId);

        return entries.stream()
                .map(this::toResponseWithSubject)
                .toList();
    }

    private TimetableEntryResponse toResponseWithSubject(TimetableEntry entry) {
        TimetableEntryResponse response = timetableEntryMapper.toResponse(entry);

        TeacherLessonAssignment assignment = assignmentRepository.findById(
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

    private void validateTeacherExists(UUID teacherId) {
        if (!teacherRepository.existsById(teacherId)) {
            throw new ResourceNotFoundException("Teacher not found: " + teacherId);
        }
    }

    /**
     * Validates that no non-soft-deleted timetable entry already occupies the given
     * class slot or teacher slot within the academic year. When {@code excludeId}
     * is non-null, the entry with that ID is excluded (used when moving a lesson
     * so its own current slot is not a false clash).
     *
     * @throws ConflictException when either slot is already occupied
     */
    private void checkClashes(UUID schoolClassId, UUID academicYearId, UUID teacherId,
                              int dayOfWeek, int periodNumber, UUID excludeId) {
        if (excludeId != null) {
            if (timetableEntryRepository.existsBySchoolClassIdAndAcademicYearIdAndDayOfWeekAndPeriodNumberAndIdNot(
                    schoolClassId, academicYearId, dayOfWeek, periodNumber, excludeId)) {
                throw new ConflictException(
                        "Class " + schoolClassId
                                + " already has a lesson in academic year " + academicYearId
                                + " on day " + dayOfWeek + " period " + periodNumber);
            }
            if (timetableEntryRepository.existsByTeacherIdAndAcademicYearIdAndDayOfWeekAndPeriodNumberAndIdNot(
                    teacherId, academicYearId, dayOfWeek, periodNumber, excludeId)) {
                throw new ConflictException(
                        "Teacher " + teacherId
                                + " already has a lesson in academic year " + academicYearId
                                + " on day " + dayOfWeek + " period " + periodNumber);
            }
        } else {
            if (timetableEntryRepository.existsBySchoolClassIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
                    schoolClassId, academicYearId, dayOfWeek, periodNumber)) {
                throw new ConflictException(
                        "Class " + schoolClassId
                                + " already has a lesson in academic year " + academicYearId
                                + " on day " + dayOfWeek + " period " + periodNumber);
            }
            if (timetableEntryRepository.existsByTeacherIdAndAcademicYearIdAndDayOfWeekAndPeriodNumber(
                    teacherId, academicYearId, dayOfWeek, periodNumber)) {
                throw new ConflictException(
                        "Teacher " + teacherId
                                + " already has a lesson in academic year " + academicYearId
                                + " on day " + dayOfWeek + " period " + periodNumber);
            }
        }
    }
}
