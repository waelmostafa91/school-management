package com.schoolmanagement.people.mapper;

import com.schoolmanagement.people.dto.TeacherRequest;
import com.schoolmanagement.people.dto.TeacherResponse;
import com.schoolmanagement.people.entity.Teacher;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeacherMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Teacher toEntity(TeacherRequest request);

    TeacherResponse toResponse(Teacher entity);
}
