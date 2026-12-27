package com.schoolmanagement.security.service;

import com.schoolmanagement.security.entity.User;
import com.schoolmanagement.security.dto.UserRequest;
import com.schoolmanagement.security.dto.UserResponse;
import com.schoolmanagement.security.mapper.UserMapper;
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
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse create(UserRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("User already exists: " + request.getUsername());
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists: " + request.getEmail());
        }

        User entity = userMapper.toEntity(request);
        entity.setRole(request.getRole());
        entity.setEnabled(request.getEnabled() != null ? request.getEnabled() : true);
        User saved = userRepository.save(entity);
        log.info("Created user {} with id {}", saved.getUsername(), saved.getId());
        return userMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public UserResponse findById(UUID id) {
        return userMapper.toResponse(getEntity(id));
    }

    @Transactional
    public UserResponse update(UUID id, UserRequest request) {
        User entity = getEntity(id);

        if (!entity.getUsername().equals(request.getUsername())
                && userRepository.existsByUsername(request.getUsername())) {
            throw new ConflictException("Username already exists: " + request.getUsername());
        }
        if (!entity.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("Email already exists: " + request.getEmail());
        }

        entity.setUsername(request.getUsername());
        entity.setEmail(request.getEmail());
        entity.setPassword(request.getPassword());
        entity.setRole(request.getRole());
        entity.setEnabled(request.getEnabled() != null ? request.getEnabled() : entity.isEnabled());

        User saved = userRepository.save(entity);
        log.info("Updated user {} with id {}", saved.getUsername(), saved.getId());
        return userMapper.toResponse(saved);
    }

    @Transactional
    public void delete(UUID id) {
        User entity = getEntity(id);
        entity.markDeleted();
        userRepository.save(entity);
        log.info("Deleted (soft) user {} with id {}", entity.getUsername(), entity.getId());
    }

    private User getEntity(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }
}
