package com.schoolmanagement.subject.service;

import com.schoolmanagement.subject.dto.SubjectRequest;
import com.schoolmanagement.subject.dto.SubjectResponse;
import com.schoolmanagement.subject.entity.Subject;
import com.schoolmanagement.subject.mapper.SubjectMapper;
import com.schoolmanagement.subject.repository.SubjectRepository;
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
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final SubjectMapper subjectMapper;

    @Transactional
    public SubjectResponse create(SubjectRequest request) {
        if (subjectRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Subject already exists: " + request.getCode());
        }

        Subject entity = subjectMapper.toEntity(request);
        Subject saved = subjectRepository.save(entity);
        log.info("Created subject {} with id {}", saved.getCode(), saved.getId());
        return subjectMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<SubjectResponse> findAll() {
        return subjectRepository.findAll()
                .stream()
                .map(subjectMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SubjectResponse findById(UUID id) {
        return subjectMapper.toResponse(getEntity(id));
    }

    @Transactional
    public SubjectResponse update(UUID id, SubjectRequest request) {
        Subject entity = getEntity(id);

        if (!entity.getCode().equals(request.getCode())
                && subjectRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Subject code already exists: " + request.getCode());
        }

        entity.setCode(request.getCode());
        entity.setName(request.getName());

        Subject saved = subjectRepository.save(entity);
        log.info("Updated subject {} with id {}", saved.getCode(), saved.getId());
        return subjectMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        Subject entity = getEntity(id);
        entity.markDeleted();
        subjectRepository.save(entity);
        log.info("Deleted (soft) subject {} with id {}", entity.getCode(), entity.getId());
    }

    private Subject getEntity(UUID id) {
        return subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found: " + id));
    }
}
