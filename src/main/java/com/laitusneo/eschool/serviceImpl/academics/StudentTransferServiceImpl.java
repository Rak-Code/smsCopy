package com.laitusneo.eschool.serviceImpl.academics;

import com.laitusneo.eschool.dto.academics.StudentTransferDtos;
import com.laitusneo.eschool.entity.StudentSessionTransfer;
import com.laitusneo.eschool.repository.StudentSessionTransferRepository;
import com.laitusneo.eschool.service.academics.StudentTransferService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentTransferServiceImpl implements StudentTransferService {

    private final StudentSessionTransferRepository transferRepository;

    public StudentTransferServiceImpl(StudentSessionTransferRepository transferRepository) {
        this.transferRepository = transferRepository;
    }

    @Override
    public StudentTransferDtos.TransferResponse transferStudent(String requesterSchoolId, String performedBy, StudentTransferDtos.TransferStudentRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : requesterSchoolId;
        StudentSessionTransfer t = StudentSessionTransfer.builder()
                .schoolId(schoolId)
                .studentId(request.getStudentId())
                .fromSessionId(request.getFromSessionId())
                .toSessionId(request.getToSessionId())
                .fromClassId(request.getFromClassId())
                .fromSectionId(request.getFromSectionId())
                .toClassId(request.getToClassId())
                .toSectionId(request.getToSectionId())
                .type(request.getType())
                .remarks(request.getRemarks())
                .performedBy(performedBy)
                .build();
        t = transferRepository.save(t);
        return toResponse(t);
    }

    @Override
    public List<StudentTransferDtos.TransferResponse> bulkPromote(String requesterSchoolId, String performedBy, StudentTransferDtos.BulkPromotionRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : requesterSchoolId;
        return request.getStudentIds().stream().map(studentId -> {
            StudentSessionTransfer t = StudentSessionTransfer.builder()
                    .schoolId(schoolId)
                    .studentId(studentId)
                    .fromSessionId(request.getFromSessionId())
                    .toSessionId(request.getToSessionId())
                    .fromClassId(request.getFromClassId())
                    .fromSectionId(request.getFromSectionId())
                    .toClassId(request.getToClassId())
                    .toSectionId(request.getToSectionId())
                    .type(StudentSessionTransfer.Type.PROMOTION)
                    .remarks(request.getRemarks())
                    .performedBy(performedBy)
                    .build();
            return toResponse(transferRepository.save(t));
        }).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentTransferDtos.TransferResponse> historyForStudent(String requesterSchoolId, String studentId) {
        return transferRepository.findBySchoolIdAndStudentId(requesterSchoolId, studentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private StudentTransferDtos.TransferResponse toResponse(StudentSessionTransfer t) {
        StudentTransferDtos.TransferResponse r = new StudentTransferDtos.TransferResponse();
        r.setTransferId(t.getTransferId());
        r.setSchoolId(t.getSchoolId());
        r.setStudentId(t.getStudentId());
        r.setFromSessionId(t.getFromSessionId());
        r.setToSessionId(t.getToSessionId());
        r.setFromClassId(t.getFromClassId());
        r.setFromSectionId(t.getFromSectionId());
        r.setToClassId(t.getToClassId());
        r.setToSectionId(t.getToSectionId());
        r.setType(t.getType());
        r.setRemarks(t.getRemarks());
        r.setPerformedBy(t.getPerformedBy());
        return r;
    }
}


