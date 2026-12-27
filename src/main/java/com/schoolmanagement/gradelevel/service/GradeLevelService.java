package com.schoolmanagement.gradelevel.service;

import com.schoolmanagement.gradelevel.dto.GradeLevelRequest;
import com.schoolmanagement.gradelevel.dto.GradeLevelResponse;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import com.schoolmanagement.gradelevel.mapper.GradeLevelMapper;
import com.schoolmanagement.gradelevel.repository.GradeLevelRepository;
import com.schoolmanagement.common.exception.BadRequestException;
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
public class GradeLevelService {

    private final GradeLevelRepository gradeLevelRepository;
    private final GradeLevelMapper gradeLevelMapper;

    @Transactional
    public GradeLevelResponse create(GradeLevelRequest request) {
        if (gradeLevelRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Grade level already exists: " + request.getCode());
        }

        GradeLevel entity = gradeLevelMapper.toEntity(request);
        GradeLevel saved = gradeLevelRepository.save(entity);
        log.info("Created grade level {} with id {}", saved.getCode(), saved.getId());
        return gradeLevelMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<GradeLevelResponse> findAll() {
        return gradeLevelRepository.findAllByOrderByLevelAsc()
                .stream()
                .map(gradeLevelMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public GradeLevelResponse findById(UUID id) {
        return gradeLevelMapper.toResponse(getEntity(id));
    }

    @Transactional
    public GradeLevelResponse update(UUID id, GradeLevelRequest request) {
        GradeLevel entity = getEntity(id);

        if (!entity.getCode().equals(request.getCode())
                && gradeLevelRepository.existsByCode(request.getCode())) {
            throw new ConflictException("Grade level code already exists: " + request.getCode());
        }

        entity.setCode(request.getCode());
        entity.setName(request.getName());
        entity.setLevel(request.getLevel());

        GradeLevel saved = gradeLevelRepository.save(entity);
        log.info("Updated grade level {} with id {}", saved.getCode(), saved.getId());
        return gradeLevelMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        GradeLevel entity = getEntity(id);
        gradeLevelRepository.delete(entity);
        log.info("Deleted grade level {} with id {}", entity.getCode(), entity.getId());
    }

    private GradeLevel getEntity(UUID id) {
        return gradeLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade level not found: " + id));
    }
}
