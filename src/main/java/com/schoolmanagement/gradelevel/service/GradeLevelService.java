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

import java.util.Comparator;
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
        validateLevel(request.getLevel(), null);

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

        validateLevel(request.getLevel(), entity);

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
        entity.markDeleted();
        gradeLevelRepository.save(entity);
        log.info("Deleted (soft) grade level {} with id {}", entity.getCode(), entity.getId());
    }

    private GradeLevel getEntity(UUID id) {
        return gradeLevelRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Grade level not found: " + id));
    }

    /**
     * Validates the grade level {@code level} business rules:
     * <ul>
     *   <li>level must be at least 1</li>
     *   <li>level must be unique among non-soft-deleted grade levels</li>
     *   <li>when creating, levels must be sequential starting at 1 (the new level
     *       continues the sequence, or is 1 when no levels exist yet)</li>
     * </ul>
     */
    private void validateLevel(Integer level, GradeLevel current) {
        if (level == null || level < 1) {
            throw new BadRequestException("Level must be at least 1");
        }

        boolean isNew = current == null;
        boolean changing = !isNew && current.getLevel() != level;

        if ((isNew || changing) && gradeLevelRepository.existsByLevel(level)) {
            throw new ConflictException("Grade level already exists: " + level);
        }

        if (isNew) {
            Integer maxLevel = gradeLevelRepository.findAll().stream()
                    .map(GradeLevel::getLevel)
                    .max(Comparator.naturalOrder())
                    .orElse(0);
            int expected = maxLevel == 0 ? 1 : maxLevel + 1;
            if (level != expected) {
                throw new BadRequestException("Levels must be sequential, starting at 1");
            }
        }
    }
}
