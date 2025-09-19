package com.laitusneo.eschool.controller.academics;

import com.laitusneo.eschool.dto.academics.HomeworkDtos;
import com.laitusneo.eschool.dto.academics.HomeworkSubmissionDtos;
import com.laitusneo.eschool.service.academics.HomeworkService;
import com.laitusneo.eschool.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/academics/homework")
public class HomeworkController {

    private final HomeworkService homeworkService;

    public HomeworkController(HomeworkService homeworkService) {
        this.homeworkService = homeworkService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<HomeworkDtos.HomeworkResponse> assign(@Valid @RequestBody HomeworkDtos.AssignHomeworkRequest request) {
        return ResponseEntity.ok(
                homeworkService.assignHomework(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), request)
        );
    }

    @PutMapping("/{homeworkId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<HomeworkDtos.HomeworkResponse> update(@PathVariable String homeworkId,
                                                                @Valid @RequestBody HomeworkDtos.UpdateHomeworkRequest request) {
        return ResponseEntity.ok(
                homeworkService.updateHomework(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), homeworkId, request)
        );
    }

    @PostMapping("/{homeworkId}/close")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<Void> close(@PathVariable String homeworkId) {
        homeworkService.closeHomework(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), homeworkId);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER','STUDENT')")
    public ResponseEntity<List<HomeworkDtos.HomeworkResponse>> listByDate(@RequestParam(required = false) LocalDate start,
                                                                          @RequestParam(required = false) LocalDate end) {
        LocalDate s = start != null ? start : LocalDate.now().minusDays(7);
        LocalDate e = end != null ? end : LocalDate.now().plusDays(7);
        return ResponseEntity.ok(homeworkService.listHomeworkByDate(SecurityUtil.getCurrentSchoolId(), s, e));
    }

    @GetMapping("/class/{classId}/section/{sectionId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER','STUDENT')")
    public ResponseEntity<List<HomeworkDtos.HomeworkResponse>> listForClass(@PathVariable String classId, @PathVariable String sectionId) {
        return ResponseEntity.ok(homeworkService.listHomeworkForClass(SecurityUtil.getCurrentSchoolId(), classId, sectionId));
    }

    @GetMapping("/teacher/{teacherId}")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<List<HomeworkDtos.HomeworkResponse>> listForTeacher(@PathVariable String teacherId) {
        return ResponseEntity.ok(homeworkService.listHomeworkForTeacher(SecurityUtil.getCurrentSchoolId(), teacherId));
    }

    @PostMapping("/submit")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER','STUDENT')")
    public ResponseEntity<HomeworkSubmissionDtos.HomeworkSubmissionResponse> submit(@Valid @RequestBody HomeworkSubmissionDtos.SubmitHomeworkRequest request) {
        return ResponseEntity.ok(homeworkService.submitHomework(SecurityUtil.getCurrentSchoolId(), request));
    }

    @PostMapping("/submissions/{submissionId}/review")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<HomeworkSubmissionDtos.HomeworkSubmissionResponse> review(@PathVariable String submissionId,
                                                                                   @Valid @RequestBody HomeworkSubmissionDtos.ReviewSubmissionRequest request) {
        return ResponseEntity.ok(
                homeworkService.reviewSubmission(SecurityUtil.getCurrentSchoolId(), SecurityUtil.getCurrentUserId(), submissionId, request)
        );
    }

    @GetMapping("/{homeworkId}/submissions")
    @PreAuthorize("hasAnyRole('SCHOOL_ADMIN','TEACHER')")
    public ResponseEntity<List<HomeworkSubmissionDtos.HomeworkSubmissionResponse>> listSubmissions(@PathVariable String homeworkId) {
        return ResponseEntity.ok(homeworkService.listSubmissions(SecurityUtil.getCurrentSchoolId(), homeworkId));
    }
}
