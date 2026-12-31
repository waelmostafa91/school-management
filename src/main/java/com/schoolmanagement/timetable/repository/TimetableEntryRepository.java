package com.schoolmanagement.timetable.repository;

import com.schoolmanagement.timetable.entity.TimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, UUID> {

    List<TimetableEntry> findBySchoolClassId(UUID schoolClassId);

    List<TimetableEntry> findBySchoolClassIdAndAcademicYearId(UUID schoolClassId, UUID academicYearId);
}
