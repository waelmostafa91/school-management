package com.schoolmanagement.people.service;

import com.schoolmanagement.people.dto.StudentRequest;
import com.schoolmanagement.people.dto.StudentResponse;
import com.schoolmanagement.people.entity.Student;
import com.schoolmanagement.people.mapper.StudentMapper;
import com.schoolmanagement.people.repository.EnrolmentRepository;
import com.schoolmanagement.people.repository.ParentGuardianRepository;
import com.schoolmanagement.people.repository.StudentRepository;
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
public class StudentService {

    private final StudentRepository studentRepository;
    private final UserRepository userRepository;
    private final ParentGuardianRepository parentGuardianRepository;
    private final EnrolmentRepository enrolmentRepository;
    private final StudentMapper studentMapper;

    @Transactional
    public StudentResponse create(StudentRequest request) {
        if (request.getUserId() != null && studentRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Student already linked to user: " + request.getUserId());
        }
        if (request.getParentGuardianId() != null
                && !parentGuardianRepository.existsById(request.getParentGuardianId())) {
            throw new ResourceNotFoundException("Parent/Guardian not found: " + request.getParentGuardianId());
        }

        Student entity = studentMapper.toEntity(request);
        Student saved = studentRepository.save(entity);
        log.info("Created student {} with id {}", saved.getId(), saved.getId());
        return studentMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll()
                .stream()
                .map(studentMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(UUID id) {
        return studentMapper.toResponse(getEntity(id));
    }

    @Transactional
    public StudentResponse update(UUID id, StudentRequest request) {
        Student entity = getEntity(id);

        if (request.getUserId() != null
                && !entity.getUserId().equals(request.getUserId())
                && studentRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Student already linked to user: " + request.getUserId());
        }
        if (request.getParentGuardianId() != null
                && !parentGuardianRepository.existsById(request.getParentGuardianId())) {
            throw new ResourceNotFoundException("Parent/Guardian not found: " + request.getParentGuardianId());
        }

        entity.setUserId(request.getUserId());
        entity.setBirthdate(request.getBirthdate());
        entity.setParentGuardianId(request.getParentGuardianId());

        Student saved = studentRepository.save(entity);
        log.info("Updated student {} with id {}", saved.getId(), saved.getId());
        return studentMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Student entity = getEntity(id);
        // RESTRICT: a student cannot be deleted while enrolled in a class.
        if (enrolmentRepository.existsByStudentId(entity.getId())) {
            throw new ConflictException(
                    "Cannot delete student with id " + id + " — enrolments exist");
        }
        entity.markDeleted();
        studentRepository.save(entity);
        log.info("Deleted (soft) student {} with id {}", entity.getId(), entity.getId());
    }

    private Student getEntity(UUID id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found: " + id));
    }
}
