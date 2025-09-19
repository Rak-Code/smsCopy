package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.HomeworkSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HomeworkSubmissionRepository extends JpaRepository<HomeworkSubmission, String> {
    List<HomeworkSubmission> findBySchoolIdAndHomeworkId(String schoolId, String homeworkId);
    List<HomeworkSubmission> findBySchoolIdAndStudentId(String schoolId, String studentId);
    Optional<HomeworkSubmission> findBySchoolIdAndHomeworkIdAndStudentId(String schoolId, String homeworkId, String studentId);
}


