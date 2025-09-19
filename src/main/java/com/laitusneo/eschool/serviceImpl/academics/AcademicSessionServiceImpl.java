package com.laitusneo.eschool.serviceImpl.academics;

import com.laitusneo.eschool.dto.academics.SessionDtos;
import com.laitusneo.eschool.entity.AcademicSession;
import com.laitusneo.eschool.repository.AcademicSessionRepository;
import com.laitusneo.eschool.service.academics.AcademicSessionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Collectors;

@Service
@Transactional
public class AcademicSessionServiceImpl implements AcademicSessionService {

    private final AcademicSessionRepository sessionRepository;

    public AcademicSessionServiceImpl(AcademicSessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    @Override
    public SessionDtos.SessionResponse createSession(String requesterSchoolId, SessionDtos.CreateSessionRequest request) {
        String schoolId = request.getSchoolId() != null ? request.getSchoolId() : requesterSchoolId;

        AcademicSession session = AcademicSession.builder()
                .schoolId(schoolId)
                .sessionCode(request.getSessionCode())
                .name(request.getName())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(AcademicSession.Status.ACTIVE)
                .build();
        session = sessionRepository.save(session);
        return toResponse(session);
    }

    @Override
    public SessionDtos.SessionResponse updateSession(String requesterSchoolId, String sessionId, SessionDtos.UpdateSessionRequest request) {
        AcademicSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Session not found"));

        if (request.getName() != null) session.setName(request.getName());
        if (request.getStartDate() != null) session.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) session.setEndDate(request.getEndDate());
        if (request.getStatus() != null) session.setStatus(request.getStatus());
        return toResponse(sessionRepository.save(session));
    }

    @Override
    public void archiveSession(String requesterSchoolId, String sessionId) {
        AcademicSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
        session.setStatus(AcademicSession.Status.ARCHIVED);
        sessionRepository.save(session);
    }

    @Override
    public void deleteSession(String requesterSchoolId, String sessionId) {
        AcademicSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
        // Soft constraint: In real system, verify no active dependencies
        sessionRepository.delete(session);
    }

    @Override
    @Transactional(readOnly = true)
    public SessionDtos.SessionResponse getSession(String requesterSchoolId, String sessionId) {
        AcademicSession session = sessionRepository.findById(sessionId)
                .filter(s -> s.getSchoolId().equals(requesterSchoolId))
                .orElseThrow(() -> new NoSuchElementException("Session not found"));
        return toResponse(session);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SessionDtos.SessionResponse> listSessions(String requesterSchoolId, AcademicSession.Status status) {
        List<AcademicSession> list = status == null
                ? sessionRepository.findBySchoolId(requesterSchoolId)
                : sessionRepository.findBySchoolIdAndStatus(requesterSchoolId, status);
        return list.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private SessionDtos.SessionResponse toResponse(AcademicSession session) {
        SessionDtos.SessionResponse resp = new SessionDtos.SessionResponse();
        resp.setSessionId(session.getSessionId());
        resp.setSchoolId(session.getSchoolId());
        resp.setSessionCode(session.getSessionCode());
        resp.setName(session.getName());
        resp.setStartDate(session.getStartDate());
        resp.setEndDate(session.getEndDate());
        resp.setStatus(session.getStatus());
        return resp;
    }
}


