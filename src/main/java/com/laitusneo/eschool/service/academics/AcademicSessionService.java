package com.laitusneo.eschool.service.academics;

import com.laitusneo.eschool.dto.academics.SessionDtos;
import com.laitusneo.eschool.entity.AcademicSession;

import java.util.List;

public interface AcademicSessionService {
    SessionDtos.SessionResponse createSession(String requesterSchoolId, SessionDtos.CreateSessionRequest request);
    SessionDtos.SessionResponse updateSession(String requesterSchoolId, String sessionId, SessionDtos.UpdateSessionRequest request);
    void archiveSession(String requesterSchoolId, String sessionId);
    void deleteSession(String requesterSchoolId, String sessionId);
    SessionDtos.SessionResponse getSession(String requesterSchoolId, String sessionId);
    List<SessionDtos.SessionResponse> listSessions(String requesterSchoolId, AcademicSession.Status status);
}


