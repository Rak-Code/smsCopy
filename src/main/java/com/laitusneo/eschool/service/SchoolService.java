package com.laitusneo.eschool.service;

import com.laitusneo.eschool.entity.School;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface SchoolService {

    /**
     * Create a new school
     */
    School createSchool(School school);

    /**
     * Get all schools with pagination
     */
    Page<School> getAllSchools(Pageable pageable);

    /**
     * Get all schools without pagination
     */
    List<School> getAllSchools();

    /**
     * Get school by ID
     */
    Optional<School> getSchoolById(String schoolId);

    /**
     * Get school by school code
     */
    Optional<School> getSchoolByCode(String schoolCode);

    /**
     * Update an existing school
     */
    School updateSchool(String schoolId, School schoolDetails);

    /**
     * Change school status
     */
    School changeSchoolStatus(String schoolId, School.Status status);

    /**
     * Delete a school
     */
    void deleteSchool(String schoolId);

    /**
     * Get schools by status
     */
    List<School> getSchoolsByStatus(School.Status status);

    /**
     * Get schools by type
     */
    List<School> getSchoolsByType(School.SchoolType schoolType);

    /**
     * Search schools by name
     */
    List<School> searchSchoolsByName(String name);

    /**
     * Get schools by city
     */
    List<School> getSchoolsByCity(String city);

    /**
     * Get schools by state
     */
    List<School> getSchoolsByState(String state);
}


