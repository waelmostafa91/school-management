package com.schoolmanagement.timetable.mapper;

import com.schoolmanagement.timetable.dto.TimetableEntryResponse;
import com.schoolmanagement.timetable.entity.TimetableEntry;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface TimetableEntryMapper {

    TimetableEntryResponse toResponse(TimetableEntry entity);
}
