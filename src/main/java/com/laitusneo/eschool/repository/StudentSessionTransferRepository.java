package com.laitusneo.eschool.repository;

import com.laitusneo.eschool.entity.StudentSessionTransfer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentSessionTransferRepository extends JpaRepository<StudentSessionTransfer, String> {
    List<StudentSessionTransfer> findBySchoolIdAndStudentId(String schoolId, String studentId);
    List<StudentSessionTransfer> findBySchoolIdAndFromSessionId(String schoolId, String fromSessionId);
    List<StudentSessionTransfer> findBySchoolIdAndToSessionId(String schoolId, String toSessionId);
}


