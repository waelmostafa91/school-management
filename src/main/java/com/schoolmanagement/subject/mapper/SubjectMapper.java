package com.schoolmanagement.subject.mapper;

import com.schoolmanagement.subject.dto.SubjectRequest;
import com.schoolmanagement.subject.dto.SubjectResponse;
import com.schoolmanagement.subject.entity.Subject;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SubjectMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Subject toEntity(SubjectRequest request);

    SubjectResponse toResponse(Subject entity);
}
