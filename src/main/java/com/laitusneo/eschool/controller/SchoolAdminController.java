package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.CreateSchoolAdminRequest;
import com.laitusneo.eschool.dto.UpdateSchoolAdminRequest;
import com.laitusneo.eschool.dto.SchoolAdminResponse;
import com.laitusneo.eschool.service.SchoolAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/school-admins")
@CrossOrigin(origins = "*")
public class SchoolAdminController {

    @Autowired
    private SchoolAdminService schoolAdminService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse> createSchoolAdmin(@RequestBody CreateSchoolAdminRequest request) {
        String result = schoolAdminService.createSchoolAdmin(request);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(new ApiResponse(true, result, null));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, result, null));
        }
    }

    @GetMapping("/school/{schoolId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse> getSchoolAdminsBySchool(@PathVariable String schoolId) {
        List<SchoolAdminResponse> schoolAdmins = schoolAdminService.getSchoolAdminsBySchool(schoolId);
        return ResponseEntity.ok(new ApiResponse(true, "School admins retrieved successfully", schoolAdmins));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse> getSchoolAdminById(@PathVariable String userId) {
        SchoolAdminResponse schoolAdmin = schoolAdminService.getSchoolAdminById(userId);

        if (schoolAdmin != null) {
            return ResponseEntity.ok(new ApiResponse(true, "School admin retrieved successfully", schoolAdmin));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "School admin not found", null));
        }
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse> updateSchoolAdmin(
            @PathVariable String userId,
            @RequestBody UpdateSchoolAdminRequest request) {
        String result = schoolAdminService.updateSchoolAdmin(userId, request);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(new ApiResponse(true, result, null));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, result, null));
        }
    }

    @PutMapping("/{userId}/status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse> updateSchoolAdminStatus(
            @PathVariable String userId,
            @RequestParam String status) {
        String result = schoolAdminService.updateSchoolAdminStatus(userId, status);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(new ApiResponse(true, result, null));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, result, null));
        }
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public ResponseEntity<ApiResponse> deleteSchoolAdmin(@PathVariable String userId) {
        String result = schoolAdminService.deleteSchoolAdmin(userId);

        if (result.contains("successfully")) {
            return ResponseEntity.ok(new ApiResponse(true, result, null));
        } else {
            return ResponseEntity.badRequest().body(new ApiResponse(false, result, null));
        }
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'PLATFORM_ADMIN')")
    public ResponseEntity<ApiResponse> getAllSchoolAdmins() {
        List<SchoolAdminResponse> schoolAdmins = schoolAdminService.getAllSchoolAdmins();
        return ResponseEntity.ok(new ApiResponse(true, "All school admins retrieved successfully", schoolAdmins));
    }

    public static class ApiResponse {
        private boolean success;
        private String message;
        private Object data;

        public ApiResponse(boolean success, String message, Object data) {
            this.success = success;
            this.message = message;
            this.data = data;
        }

        // Getters and setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public Object getData() { return data; }
        public void setData(Object data) { this.data = data; }
    }
}