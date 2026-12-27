package com.schoolmanagement.people.service;

import com.schoolmanagement.people.dto.ParentGuardianRequest;
import com.schoolmanagement.people.dto.ParentGuardianResponse;
import com.schoolmanagement.people.entity.ParentGuardian;
import com.schoolmanagement.people.mapper.ParentGuardianMapper;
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
public class ParentGuardianService {

    private final ParentGuardianRepository parentGuardianRepository;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final ParentGuardianMapper parentGuardianMapper;

    @Transactional
    public ParentGuardianResponse create(ParentGuardianRequest request) {
        if (request.getUserId() != null
                && parentGuardianRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Parent/Guardian already linked to user: " + request.getUserId());
        }

        ParentGuardian entity = parentGuardianMapper.toEntity(request);
        ParentGuardian saved = parentGuardianRepository.save(entity);
        log.info("Created parent/guardian {} with id {}", saved.getId(), saved.getId());
        return parentGuardianMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<ParentGuardianResponse> findAll() {
        return parentGuardianRepository.findAll()
                .stream()
                .map(parentGuardianMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public ParentGuardianResponse findById(UUID id) {
        return parentGuardianMapper.toResponse(getEntity(id));
    }

    @Transactional
    public ParentGuardianResponse update(UUID id, ParentGuardianRequest request) {
        ParentGuardian entity = getEntity(id);

        if (request.getUserId() != null
                && !entity.getUserId().equals(request.getUserId())
                && parentGuardianRepository.existsByUserId(request.getUserId())) {
            throw new ConflictException("Parent/Guardian already linked to user: " + request.getUserId());
        }

        entity.setUserId(request.getUserId());
        entity.setPhone(request.getPhone());
        entity.setEmail(request.getEmail());
        entity.setRelationship(request.getRelationship());

        ParentGuardian saved = parentGuardianRepository.save(entity);
        log.info("Updated parent/guardian {} with id {}", saved.getId(), saved.getId());
        return parentGuardianMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        ParentGuardian entity = getEntity(id);
        // RESTRICT: a parent/guardian cannot be deleted while responsible for students.
        if (studentRepository.existsByParentGuardianId(entity.getId())) {
            throw new ConflictException(
                    "Cannot delete parent/guardian with id " + id + " — students exist");
        }
        entity.markDeleted();
        parentGuardianRepository.save(entity);
        log.info("Deleted (soft) parent/guardian {} with id {}", entity.getId(), entity.getId());
    }

    private ParentGuardian getEntity(UUID id) {
        return parentGuardianRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Parent/Guardian not found: " + id));
    }
}
