package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassSubjectRepository extends JpaRepository<ClassSubject, String> {
    List<ClassSubject> findBySchoolAndAcademicSessionAndSchoolClass(School school, AcademicSession academicSession, SchoolClass schoolClass);
    List<ClassSubject> findBySchoolAndAcademicSessionAndSchoolClassAndSection(School school, AcademicSession academicSession, SchoolClass schoolClass, ClassSection section);
    Optional<ClassSubject> findBySchoolAndAcademicSessionAndSchoolClassAndSectionAndNameIgnoreCase(School school, AcademicSession academicSession, SchoolClass schoolClass, ClassSection section, String name);
}


