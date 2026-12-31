package com.schoolmanagement.timetable.mapper;

import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.entity.TimetableEntry;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface TimetableEntryMapper {

    TimetableEntryMapper INSTANCE = Mappers.getMapper(TimetableEntryMapper.class);

    @Mapping(target = "subjectId", ignore = true)
    @Mapping(target = "subjectName", ignore = true)
    TimetableEntryResponse toResponse(TimetableEntry entity);
}
