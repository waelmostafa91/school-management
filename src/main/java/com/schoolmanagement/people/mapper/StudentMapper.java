package com.schoolmanagement.people.mapper;

import com.schoolmanagement.people.dto.StudentRequest;
import com.schoolmanagement.people.dto.StudentResponse;
import com.schoolmanagement.people.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface StudentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    Student toEntity(StudentRequest request);

    StudentResponse toResponse(Student entity);
}
