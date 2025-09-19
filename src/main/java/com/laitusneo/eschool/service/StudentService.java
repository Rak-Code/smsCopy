package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.student.StudentDtos.*;
import org.springframework.data.domain.Page;

import java.time.Year;
import java.util.List;

public interface StudentService {

    // Student Registration and Management
    StudentResponse registerStudent(StudentRegistrationRequest request);
    
    StudentResponse updateStudent(String studentId, String schoolId, StudentUpdateRequest request);
    
    StudentResponse getStudentById(String studentId, String schoolId);
    
    StudentResponse getStudentByAdmissionNumber(String admissionNumber, String schoolId);
    
    StudentResponse getStudentByStudentCode(String studentCode, String schoolId);
    
    void deleteStudent(String studentId, String schoolId);

    // Student Enrollment Management
    StudentEnrollmentResponse enrollStudent(StudentEnrollmentRequest request);
    
    StudentEnrollmentResponse updateEnrollment(String enrollmentId, String schoolId, StudentEnrollmentRequest request);
    
    List<StudentEnrollmentResponse> getStudentEnrollmentHistory(String studentId, String schoolId);
    
    StudentEnrollmentResponse getCurrentEnrollment(String studentId, String schoolId);

    // Student Listing and Search
    StudentListResponse getStudents(String schoolId, StudentFilterRequest filterRequest);
    
    StudentListResponse searchStudents(String schoolId, String searchTerm, int page, int size);
    
    List<StudentSummaryResponse> getStudentsByClass(String classId, String schoolId, Year academicYear);
    
    List<StudentSummaryResponse> getActiveStudents(String schoolId);

    // Student Reports
    StudentReportResponse generateStudentReport(String schoolId, StudentFilterRequest filterRequest);
    
    StudentReportResponse getStudentsByGender(String schoolId, String gender);
    
    StudentReportResponse getStudentsByReligion(String schoolId, String religion);
    
    StudentReportResponse getStudentsByVillage(String schoolId, String village);
    
    StudentReportResponse getStudentsWithScholarship(String schoolId);
    
    StudentReportResponse getStudentsByStatus(String schoolId, String status);

    // RFID Card Management
    StudentResponse assignRfidCard(String studentId, String schoolId, String rfidCardNumber);
    
    StudentResponse removeRfidCard(String studentId, String schoolId);
    
    StudentResponse getStudentByRfidCard(String rfidCardNumber);
    
    List<StudentSummaryResponse> getStudentsWithoutRfidCards(String schoolId);

    // Bulk Operations
    List<StudentResponse> bulkUpdateStudents(String schoolId, List<StudentUpdateRequest> requests);
    
    List<StudentEnrollmentResponse> bulkEnrollStudents(List<StudentEnrollmentRequest> requests);

    // Statistics and Analytics
    StudentReportSummary getStudentStatistics(String schoolId);
    
    StudentReportSummary getStudentStatisticsByAcademicYear(String schoolId, Year academicYear);

    // Validation Methods
    boolean isAdmissionNumberAvailable(String admissionNumber, String schoolId);
    
    boolean isStudentCodeAvailable(String studentCode, String schoolId);
    
    boolean isRfidCardAvailable(String rfidCardNumber);

    // Transfer and Promotion
    StudentResponse transferStudent(String studentId, String fromSchoolId, String toSchoolId);
    
    List<StudentEnrollmentResponse> promoteStudents(String schoolId, Year fromYear, Year toYear, List<String> studentIds);
}
