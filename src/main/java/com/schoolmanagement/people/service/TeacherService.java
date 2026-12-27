package com.schoolmanagement.people.service;

import com.schoolmanagement.academic.repository.SchoolClassRepository;
import com.schoolmanagement.people.dto.TeacherRequest;
import com.schoolmanagement.people.dto.TeacherResponse;
import com.schoolmanagement.people.entity.Teacher;
import com.schoolmanagement.people.mapper.TeacherMapper;
import com.schoolmanagement.people.repository.TeacherRepository;
import com.schoolmanagement.security.repository.UserRepository;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository teacherRepository;
    private final UserRepository userRepository;
    private final SchoolClassRepository schoolClassRepository;
    private final TeacherMapper teacherMapper;

    @Transactional
    public TeacherResponse create(TeacherRequest request) {
        if (request.getUserId() != null && teacherRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Teacher already linked to user: " + request.getUserId());
        }
        if (request.getEmployeeId() != null
                && teacherRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new ConflictException("Employee ID already exists: " + request.getEmployeeId());
        }

        Teacher entity = teacherMapper.toEntity(request);
        Teacher saved = teacherRepository.save(entity);
        log.info("Created teacher {} with id {}", saved.getId(), saved.getId());
        return teacherMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TeacherResponse> findAll() {
        return teacherRepository.findAll()
                .stream()
                .map(teacherMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TeacherResponse findById(UUID id) {
        return teacherMapper.toResponse(getEntity(id));
    }

    @Transactional
    public TeacherResponse update(UUID id, TeacherRequest request) {
        Teacher entity = getEntity(id);

        if (request.getUserId() != null
                && !entity.getUserId().equals(request.getUserId())
                && teacherRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Teacher already linked to user: " + request.getUserId());
        }
        if (request.getEmployeeId() != null
                && !entity.getEmployeeId().equals(request.getEmployeeId())
                && teacherRepository.existsByEmployeeId(request.getEmployeeId())) {
            throw new ConflictException("Employee ID already exists: " + request.getEmployeeId());
        }

        entity.setUserId(request.getUserId());
        entity.setEmployeeId(request.getEmployeeId());
        entity.setHireDate(request.getHireDate());

        Teacher saved = teacherRepository.save(entity);
        log.info("Updated teacher {} with id {}", saved.getId(), saved.getId());
        return teacherMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Teacher entity = getEntity(id);
        // RESTRICT: a teacher cannot be deleted while assigned as homeroom teacher of a class.
        if (schoolClassRepository.existsByHomeroomTeacherId(entity.getId())) {
            throw new ConflictException(
                    "Cannot delete teacher with id " + id + " — assigned as homeroom teacher of a class");
        }
        entity.markDeleted();
        teacherRepository.save(entity);
        log.info("Deleted (soft) teacher {} with id {}", entity.getId(), entity.getId());
    }

    private Teacher getEntity(UUID id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found: " + id));
    }
}
