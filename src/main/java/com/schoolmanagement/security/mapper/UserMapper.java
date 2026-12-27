package com.schoolmanagement.security.mapper;

import com.schoolmanagement.security.dto.UserRequest;
import com.schoolmanagement.security.dto.UserResponse;
import com.schoolmanagement.security.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    User toEntity(UserRequest request);

    UserResponse toResponse(User entity);
}
