package com.schoolmanagement.people.mapper;

import com.schoolmanagement.people.dto.ParentGuardianRequest;
import com.schoolmanagement.people.dto.ParentGuardianResponse;
import com.schoolmanagement.people.entity.ParentGuardian;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ParentGuardianMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    ParentGuardian toEntity(ParentGuardianRequest request);

    ParentGuardianResponse toResponse(ParentGuardian entity);
}
