package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ClassSectionRepository extends JpaRepository<ClassSection, String> {
    List<ClassSection> findBySchoolAndAcademicSessionAndSchoolClass(School school, AcademicSession academicSession, SchoolClass schoolClass);
    Optional<ClassSection> findBySchoolAndAcademicSessionAndSchoolClassAndCodeIgnoreCase(School school, AcademicSession academicSession, SchoolClass schoolClass, String code);
}


