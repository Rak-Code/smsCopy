package com.laitusneo.eschool.service.academics;

import com.laitusneo.eschool.dto.academics.StudentTransferDtos;

import java.util.List;

public interface StudentTransferService {
    StudentTransferDtos.TransferResponse transferStudent(String requesterSchoolId, String performedBy, StudentTransferDtos.TransferStudentRequest request);
    List<StudentTransferDtos.TransferResponse> bulkPromote(String requesterSchoolId, String performedBy, StudentTransferDtos.BulkPromotionRequest request);
    List<StudentTransferDtos.TransferResponse> historyForStudent(String requesterSchoolId, String studentId);
}


