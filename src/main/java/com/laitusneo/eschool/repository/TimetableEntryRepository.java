package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

public interface TimetableEntryRepository extends JpaRepository<TimetableEntry, String> {
    List<TimetableEntry> findBySchoolAndAcademicSessionAndSchoolClassAndSectionAndDayOfWeek(
            School school,
            AcademicSession academicSession,
            SchoolClass schoolClass,
            ClassSection section,
            DayOfWeek dayOfWeek
    );

    List<TimetableEntry> findBySchoolAndAcademicSessionAndTeacherIdAndDayOfWeek(
            School school,
            AcademicSession academicSession,
            String teacherId,
            DayOfWeek dayOfWeek
    );

    List<TimetableEntry> findBySchoolAndAcademicSessionAndSchoolClass(School school, AcademicSession academicSession, SchoolClass schoolClass);

    List<TimetableEntry> findBySchoolAndAcademicSessionAndTeacherIdAndDayOfWeekAndStartTimeLessThanAndEndTimeGreaterThan(
            School school,
            AcademicSession academicSession,
            String teacherId,
            DayOfWeek dayOfWeek,
            LocalTime startBefore,
            LocalTime endAfter
    );
}


