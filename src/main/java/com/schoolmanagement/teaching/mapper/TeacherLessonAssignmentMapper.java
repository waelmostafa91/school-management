package com.schoolmanagement.teaching.mapper;

import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentRequest;
import com.schoolmanagement.teaching.dto.TeacherLessonAssignmentResponse;
import com.schoolmanagement.teaching.entity.TeacherLessonAssignment;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TeacherLessonAssignmentMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    TeacherLessonAssignment toEntity(TeacherLessonAssignmentRequest request);

    TeacherLessonAssignmentResponse toResponse(TeacherLessonAssignment entity);
}
