package com.laitusneo.eschool.controller.academics;

import com.laitusneo.eschool.dto.academics.SessionDtos;
import com.laitusneo.eschool.entity.AcademicSession;
import com.laitusneo.eschool.service.academics.AcademicSessionService;
import com.laitusneo.eschool.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/academics/sessions")
public class AcademicSessionController {

    private final AcademicSessionService sessionService;

    public AcademicSessionController(AcademicSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN')")
    public ResponseEntity<SessionDtos.SessionResponse> create(@Valid @RequestBody SessionDtos.CreateSessionRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : SecurityUtil.getCurrentSchoolId();
        return ResponseEntity.ok(sessionService.createSession(schoolId, request));
    }

    @PutMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN')")
    public ResponseEntity<SessionDtos.SessionResponse> update(@PathVariable String sessionId,
                                                              @Valid @RequestBody SessionDtos.UpdateSessionRequest request) {
        return ResponseEntity.ok(sessionService.updateSession(SecurityUtil.getCurrentSchoolId(), sessionId, request));
    }

    @PostMapping("/{sessionId}/archive")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN')")
    public ResponseEntity<Void> archive(@PathVariable String sessionId) {
        sessionService.archiveSession(SecurityUtil.getCurrentSchoolId(), sessionId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable String sessionId) {
        sessionService.deleteSession(SecurityUtil.getCurrentSchoolId(), sessionId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{sessionId}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<SessionDtos.SessionResponse> get(@PathVariable String sessionId) {
        return ResponseEntity.ok(sessionService.getSession(SecurityUtil.getCurrentSchoolId(), sessionId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','PLATFORM_ADMIN','SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<List<SessionDtos.SessionResponse>> list(@RequestParam(required = false) AcademicSession.Status status) {
        return ResponseEntity.ok(sessionService.listSessions(SecurityUtil.getCurrentSchoolId(), status));
    }
}
