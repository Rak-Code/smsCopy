package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.AcademicSession;
import com.laitusneo.eschool.entity.School;
import com.laitusneo.eschool.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SchoolClassRepository extends JpaRepository<SchoolClass, String> {
    List<SchoolClass> findBySchoolAndAcademicSession(School school, AcademicSession academicSession);
    Optional<SchoolClass> findBySchoolAndAcademicSessionAndNameIgnoreCase(School school, AcademicSession academicSession, String name);
}


