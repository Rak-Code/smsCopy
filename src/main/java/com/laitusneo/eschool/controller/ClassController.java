package com.laitusneo.eschool.controller;

import com.laitusneo.eschool.dto.classmgmt.CreateClassRequest;
import com.laitusneo.eschool.dto.classmgmt.SchoolClassResponse;
import com.laitusneo.eschool.dto.classmgmt.UpdateClassRequest;
import com.laitusneo.eschool.service.SchoolClassService;
import com.laitusneo.eschool.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/school/classes")
public class ClassController {

    private final SchoolClassService schoolClassService;

    public ClassController(SchoolClassService schoolClassService) {
        this.schoolClassService = schoolClassService;
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PostMapping
    public ResponseEntity<SchoolClassResponse> create(@Valid @RequestBody CreateClassRequest request) {
        String schoolId = SecurityUtil.getCurrentSchoolId();
        SchoolClassResponse created = schoolClassService.createClass(schoolId, request);
        return ResponseEntity.created(URI.create("/api/school/classes/" + created.getClassId())).body(created);
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @PutMapping("/{classId}")
    public ResponseEntity<SchoolClassResponse> update(@PathVariable String classId,
                                                      @Valid @RequestBody UpdateClassRequest request) {
        String schoolId = SecurityUtil.getCurrentSchoolId();
        return ResponseEntity.ok(schoolClassService.updateClass(schoolId, classId, request));
    }

    @PreAuthorize("hasRole('SCHOOL_ADMIN')")
    @DeleteMapping("/{classId}")
    public ResponseEntity<Void> delete(@PathVariable String classId) {
        String schoolId = SecurityUtil.getCurrentSchoolId();
        schoolClassService.deleteClass(schoolId, classId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PLATFORM_ADMIN','SUPER_ADMIN')")
    @GetMapping("/{classId}")
    public ResponseEntity<SchoolClassResponse> getById(@PathVariable String classId) {
        String schoolId = SecurityUtil.getCurrentSchoolId();
        return ResponseEntity.ok(schoolClassService.getClassById(schoolId, classId));
    }

    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','PLATFORM_ADMIN','SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<SchoolClassResponse>> list(@RequestParam String sessionId) {
        String schoolId = SecurityUtil.getCurrentSchoolId();
        return ResponseEntity.ok(schoolClassService.listClasses(schoolId, sessionId));
    }
}


