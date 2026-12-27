package com.schoolmanagement.academic.mapper;

import com.schoolmanagement.academic.dto.SchoolClassRequest;
import com.schoolmanagement.academic.dto.SchoolClassResponse;
import com.schoolmanagement.academic.entity.SchoolClass;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SchoolClassMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    SchoolClass toEntity(SchoolClassRequest request);

    SchoolClassResponse toResponse(SchoolClass entity);
}
