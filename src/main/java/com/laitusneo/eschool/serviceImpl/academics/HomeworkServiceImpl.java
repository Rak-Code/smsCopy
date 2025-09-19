package com.laitusneo.eschool.serviceImpl.academics;

import com.laitusneo.eschool.dto.academics.HomeworkDtos;
import com.laitusneo.eschool.dto.academics.HomeworkSubmissionDtos;
import com.laitusneo.eschool.entity.Homework;
import com.laitusneo.eschool.entity.HomeworkSubmission;
import com.laitusneo.eschool.repository.HomeworkRepository;
import com.laitusneo.eschool.repository.HomeworkSubmissionRepository;
import com.laitusneo.eschool.service.academics.HomeworkService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class HomeworkServiceImpl implements HomeworkService {

    private final HomeworkRepository homeworkRepository;
    private final HomeworkSubmissionRepository submissionRepository;

    public HomeworkServiceImpl(HomeworkRepository homeworkRepository, HomeworkSubmissionRepository submissionRepository) {
        this.homeworkRepository = homeworkRepository;
        this.submissionRepository = submissionRepository;
    }

    @Override
    public HomeworkDtos.HomeworkResponse assignHomework(String requesterSchoolId, String teacherId, HomeworkDtos.AssignHomeworkRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : requesterSchoolId;

        Homework hw = Homework.builder()
                .schoolId(schoolId)
                .sessionId(request.getSessionId())
                .classId(request.getClassId())
                .sectionId(request.getSectionId())
                .subjectId(request.getSubjectId())
                .teacherId(teacherId)
                .title(request.getTitle())
                .description(request.getDescription())
                .dueDate(request.getDueDate())
                .status(Homework.Status.ASSIGNED)
                .build();
        hw = homeworkRepository.save(hw);

        // Mock notify via SMS/WhatsApp integration here (no-op for now)

        return toResponse(hw);
    }

    @Override
    public HomeworkDtos.HomeworkResponse updateHomework(String requesterSchoolId, String teacherId, String homeworkId, HomeworkDtos.UpdateHomeworkRequest request) {
        Homework hw = homeworkRepository.findById(homeworkId)
                .filter(h -> h.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Homework not found"));
        if (request.getTitle() != null) hw.setTitle(request.getTitle());
        if (request.getDescription() != null) hw.setDescription(request.getDescription());
        if (request.getDueDate() != null) hw.setDueDate(request.getDueDate());
        if (request.getStatus() != null) hw.setStatus(request.getStatus());
        return toResponse(homeworkRepository.save(hw));
    }

    @Override
    public void closeHomework(String requesterSchoolId, String teacherId, String homeworkId) {
        Homework hw = homeworkRepository.findById(homeworkId)
                .filter(h -> h.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Homework not found"));
        hw.setStatus(Homework.Status.CLOSED);
        homeworkRepository.save(hw);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeworkDtos.HomeworkResponse> listHomeworkForClass(String requesterSchoolId, String classId, String sectionId) {
        return homeworkRepository.findBySchoolIdAndClassIdAndSectionId(requesterSchoolId, classId, sectionId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeworkDtos.HomeworkResponse> listHomeworkForTeacher(String requesterSchoolId, String teacherId) {
        return homeworkRepository.findBySchoolIdAndTeacherId(requesterSchoolId, teacherId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeworkDtos.HomeworkResponse> listHomeworkByDate(String requesterSchoolId, LocalDate start, LocalDate end) {
        return homeworkRepository.findBySchoolIdAndDueDateBetween(requesterSchoolId, start, end)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Override
    public HomeworkSubmissionDtos.HomeworkSubmissionResponse submitHomework(String requesterSchoolId, HomeworkSubmissionDtos.SubmitHomeworkRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : requesterSchoolId;
        HomeworkSubmission sub = HomeworkSubmission.builder()
                .schoolId(schoolId)
                .homeworkId(request.getHomeworkId())
                .studentId(request.getStudentId())
                .attachmentUrl(request.getAttachmentUrl())
                .notes(request.getNotes())
                .status(HomeworkSubmission.Status.SUBMITTED)
                .build();
        sub = submissionRepository.save(sub);
        return toResponse(sub);
    }

    @Override
    public HomeworkSubmissionDtos.HomeworkSubmissionResponse reviewSubmission(String requesterSchoolId, String teacherId, String submissionId, HomeworkSubmissionDtos.ReviewSubmissionRequest request) {
        HomeworkSubmission sub = submissionRepository.findById(submissionId)
                .filter(s -> s.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Submission not found"));
        sub.setGradedBy(teacherId);
        sub.setGradedAt(LocalDateTime.now());
        if (request.getGrade() != null) sub.setGrade(request.getGrade());
        if (request.getFeedback() != null) sub.setFeedback(request.getFeedback());
        if (request.getStatus() != null) sub.setStatus(request.getStatus());
        return toResponse(submissionRepository.save(sub));
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeworkSubmissionDtos.HomeworkSubmissionResponse> listSubmissions(String requesterSchoolId, String homeworkId) {
        return submissionRepository.findBySchoolIdAndHomeworkId(requesterSchoolId, homeworkId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    private HomeworkDtos.HomeworkResponse toResponse(Homework hw) {
        HomeworkDtos.HomeworkResponse r = new HomeworkDtos.HomeworkResponse();
        r.setHomeworkId(hw.getHomeworkId());
        r.setSchoolId(hw.getSchoolId());
        r.setSessionId(hw.getSessionId());
        r.setClassId(hw.getClassId());
        r.setSectionId(hw.getSectionId());
        r.setSubjectId(hw.getSubjectId());
        r.setTeacherId(hw.getTeacherId());
        r.setTitle(hw.getTitle());
        r.setDescription(hw.getDescription());
        r.setDueDate(hw.getDueDate());
        r.setStatus(hw.getStatus());
        return r;
    }

    private HomeworkSubmissionDtos.HomeworkSubmissionResponse toResponse(HomeworkSubmission sub) {
        HomeworkSubmissionDtos.HomeworkSubmissionResponse r = new HomeworkSubmissionDtos.HomeworkSubmissionResponse();
        r.setSubmissionId(sub.getSubmissionId());
        r.setSchoolId(sub.getSchoolId());
        r.setHomeworkId(sub.getHomeworkId());
        r.setStudentId(sub.getStudentId());
        r.setAttachmentUrl(sub.getAttachmentUrl());
        r.setNotes(sub.getNotes());
        r.setStatus(sub.getStatus());
        r.setGradedBy(sub.getGradedBy());
        r.setGrade(sub.getGrade());
        r.setFeedback(sub.getFeedback());
        return r;
    }
}


