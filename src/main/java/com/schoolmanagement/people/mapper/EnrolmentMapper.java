package com.schoolmanagement.people.mapper;

import com.schoolmanagement.people.dto.EnrolmentRequest;
import com.schoolmanagement.people.dto.EnrolmentResponse;
import com.schoolmanagement.people.entity.Enrolment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface EnrolmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Enrolment toEntity(EnrolmentRequest request);

    EnrolmentResponse toResponse(Enrolment entity);
}
