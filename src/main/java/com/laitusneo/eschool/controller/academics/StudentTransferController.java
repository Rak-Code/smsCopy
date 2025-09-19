package com.laitusneo.eschool.controller.academics;

import com.laitusneo.eschool.dto.academics.StudentTransferDtos;
import com.laitusneo.eschool.service.academics.StudentTransferService;
import com.laitusneo.eschool.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academics/transfers")
public class StudentTransferController {

    private final StudentTransferService transferService;

    public StudentTransferController(StudentTransferService transferService) {
        this.transferService = transferService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN')")
    public ResponseEntity<StudentTransferDtos.TransferResponse> transfer(@Valid @RequestBody StudentTransferDtos.TransferStudentRequest request) {
        return ResponseEntity.ok(
                transferService.transferStudent(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), request)
        );
    }

    @PostMapping("/bulk-promotion")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN')")
    public ResponseEntity<List<StudentTransferDtos.TransferResponse>> bulkPromotion(@Valid @RequestBody StudentTransferDtos.BulkPromotionRequest request) {
        return ResponseEntity.ok(
                transferService.bulkPromote(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), request)
        );
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<List<StudentTransferDtos.TransferResponse>> history(@PathVariable String studentId) {
        return ResponseEntity.ok(
                transferService.historyForStudent(SecurityUtil.getCurrentSchoolId(), studentId)
        );
    }
}
