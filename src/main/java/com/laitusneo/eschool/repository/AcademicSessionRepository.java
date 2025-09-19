package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.AcademicSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AcademicSessionRepository extends JpaRepository<AcademicSession, String> {
    List<AcademicSession> findBySchoolId(String schoolId);
    Optional<AcademicSession> findBySchoolIdAndSessionId(String schoolId, String sessionId);
    Optional<AcademicSession> findBySchoolIdAndSessionCode(String schoolId, String sessionCode);
    List<AcademicSession> findBySchoolIdAndStatus(String schoolId, AcademicSession.Status status);
    List<AcademicSession> findBySchoolIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(String schoolId, LocalDate date1, LocalDate date2);
}


