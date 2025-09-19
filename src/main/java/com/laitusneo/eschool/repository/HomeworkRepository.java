package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.Homework;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface HomeworkRepository extends JpaRepository<Homework, String> {
    List<Homework> findBySchoolIdAndSessionId(String schoolId, String sessionId);
    List<Homework> findBySchoolIdAndClassIdAndSectionId(String schoolId, String classId, String sectionId);
    List<Homework> findBySchoolIdAndTeacherId(String schoolId, String teacherId);
    List<Homework> findBySchoolIdAndDueDateBetween(String schoolId, LocalDate start, LocalDate end);
}


