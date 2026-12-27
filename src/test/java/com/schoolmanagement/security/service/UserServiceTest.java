package com.schoolmanagement.security;

import com.schoolmanagement.security.dto.UserRequest;
import com.schoolmanagement.security.dto.UserResponse;
import com.schoolmanagement.security.entity.User;
import com.schoolmanagement.security.entity.Role;
import com.schoolmanagement.security.mapper.UserMapper;
import com.schoolmanagement.security.repository.UserRepository;
import com.schoolmanagement.security.service.UserService;
import com.schoolmanagement.common.exception.ConflictException;
import com.schoolmanagement.common.exception.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    private final UserMapper mapper = Mappers.getMapper(UserMapper.class);

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService(userRepository, mapper);
    }

    @Test
    void createSavesUser() {
        UUID userId = UUID.randomUUID();
        UserRequest request = request("jdoe", "jdoe@example.com", "password123", "STUDENT", true);
        when(userRepository.existsByUsername("jdoe")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe@example.com")).thenReturn(false);
        when(userRepository.save(any(com.schoolmanagement.security.entity.User.class)))
                .thenAnswer(invocation -> {
                    com.schoolmanagement.security.entity.User u = invocation.getArgument(0);
                    u.setId(userId);
                    return u;
                });

        UserResponse response = service.create(request);

        verify(userRepository).save(any(com.schoolmanagement.security.entity.User.class));
        assertThat(response.getUsername()).isEqualTo("jdoe");
        assertThat(response.getEmail()).isEqualTo("jdoe@example.com");
        assertThat(response.getRole()).isEqualTo(com.schoolmanagement.security.entity.Role.STUDENT);
        assertThat(response.isEnabled()).isTrue();
    }

    @Test
    void createRejectsDuplicateUsername() {
        UserRequest request = request("jdoe", "jdoe@example.com", "password123", "STUDENT", true);
        when(userRepository.existsByUsername("jdoe")).thenReturn(true);

        assertThatThrownBy(() -> service.create(request))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("jdoe");

        verify(userRepository, never()).save(any());
    }

    @Test
    void findByIdReturnsUser() {
        UUID id = UUID.randomUUID();
        com.schoolmanagement.security.entity.User user = user(id, "jdoe", "jdoe@example.com", "STUDENT", true);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));

        UserResponse result = service.findById(id);

        assertThat(result.getUsername()).isEqualTo("jdoe");
        assertThat(result.getId()).isEqualTo(id);
    }

    @Test
    void findByIdThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateUpdatesUserFields() {
        UUID id = UUID.randomUUID();
        com.schoolmanagement.security.entity.User user = user(id, "jdoe", "jdoe@example.com", "STUDENT", true);
        UserRequest request = request("jdoe_updated", "jdoe_updated@example.com", "newpass", "TEACHER", false);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.existsByUsername("jdoe_updated")).thenReturn(false);
        when(userRepository.existsByEmail("jdoe_updated@example.com")).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        UserResponse result = service.update(id, request);

        assertThat(user.getUsername()).isEqualTo("jdoe_updated");
        assertThat(user.getRole()).isEqualTo(com.schoolmanagement.security.entity.Role.TEACHER);
        assertThat(user.isEnabled()).isFalse();
        assertThat(result.getUsername()).isEqualTo("jdoe_updated");
    }

    @Test
    void updateThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        UserRequest request = request("jdoe", "jdoe@example.com", "password123", "STUDENT", true);
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(id, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void deleteSoftDeletesUser() {
        UUID id = UUID.randomUUID();
        com.schoolmanagement.security.entity.User user = user(id, "jdoe", "jdoe@example.com", "STUDENT", true);
        when(userRepository.findById(id)).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        service.delete(id);

        assertThat(user.getDeletedAt()).isNotNull();
        verify(userRepository).save(user);
    }

    @Test
    void deleteThrowsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(userRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void findAllReturnsUsers() {
        com.schoolmanagement.security.entity.User user1 = user(UUID.randomUUID(), "jdoe", "jdoe@example.com", "STUDENT", true);
        com.schoolmanagement.security.entity.User user2 = user(UUID.randomUUID(), "asmith", "asmith@example.com", "TEACHER", true);
        when(userRepository.findAll()).thenReturn(List.of(user1, user2));

        List<UserResponse> result = service.findAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getUsername()).isEqualTo("jdoe");
        assertThat(result.get(1).getUsername()).isEqualTo("asmith");
    }

    private static UserRequest request(String username, String email, String password, String role, boolean enabled) {
        return UserRequest.builder()
                .username(username)
                .email(email)
                .password(password)
                .role(com.schoolmanagement.security.entity.Role.valueOf(role))
                .enabled(enabled)
                .build();
    }

    private static com.schoolmanagement.security.entity.User user(UUID id, String username, String email,
                                                                  String role, boolean enabled) {
        return com.schoolmanagement.security.entity.User.builder()
                .id(id)
                .username(username)
                .email(email)
                .password("password")
                .role(com.schoolmanagement.security.entity.Role.valueOf(role))
                .enabled(enabled)
                .build();
    }
}
