package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.School;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolRepository extends JpaRepository<School, String> {

    Optional<School> findBySchoolCode(String schoolCode);

    List<School> findByStatus(School.Status status);

    List<School> findBySchoolType(School.SchoolType schoolType);

    List<School> findByCity(String city);

    List<School> findByState(String state);

    @Query("SELECT s FROM School s WHERE s.name LIKE %:name%")
    List<School> findByNameContaining(@Param("name") String name);

    boolean existsBySchoolCode(String schoolCode);

    boolean existsByRegistrationNumber(String registrationNumber);
}
