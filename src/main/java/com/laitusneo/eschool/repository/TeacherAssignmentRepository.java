package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TeacherAssignmentRepository extends JpaRepository<TeacherAssignment, String> {
    List<TeacherAssignment> findBySchoolAndAcademicSession(School school, AcademicSession academicSession);
    List<TeacherAssignment> findBySchoolAndAcademicSessionAndTeacherId(School school, AcademicSession academicSession, String teacherId);
    List<TeacherAssignment> findBySchoolAndAcademicSessionAndSchoolClassAndSectionAndSubjectAndTeacherId(
            School school,
            AcademicSession academicSession,
            SchoolClass schoolClass,
            ClassSection section,
            ClassSubject subject,
            String teacherId
    );

    List<TeacherAssignment> findBySchoolAndAcademicSessionAndSchoolClassAndSubjectAndPrimaryTeacherIsTrue(
            School school,
            AcademicSession academicSession,
            SchoolClass schoolClass,
            ClassSubject subject
    );

    List<TeacherAssignment> findBySchoolAndAcademicSessionAndStartDateLessThanEqualAndEndDateIsNullOrEndDateGreaterThanEqual(
            School school,
            AcademicSession academicSession,
            LocalDate onOrBefore,
            LocalDate onOrAfter
    );
}


