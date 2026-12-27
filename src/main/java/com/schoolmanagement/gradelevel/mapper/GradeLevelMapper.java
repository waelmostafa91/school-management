package com.schoolmanagement.gradelevel.mapper;

import com.schoolmanagement.gradelevel.dto.GradeLevelRequest;
import com.schoolmanagement.gradelevel.dto.GradeLevelResponse;
import com.schoolmanagement.gradelevel.entity.GradeLevel;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface GradeLevelMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    GradeLevel toEntity(GradeLevelRequest request);

    GradeLevelResponse toResponse(GradeLevel entity);
}
