package com.schoolmanagement.academic.mapper;

import com.schoolmanagement.academic.dto.TermRequest;
import com.schoolmanagement.academic.dto.TermResponse;
import com.schoolmanagement.academic.entity.Term;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TermMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "academicYearId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Term toEntity(TermRequest request);

    TermResponse toResponse(Term entity);
}
