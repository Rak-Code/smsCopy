package com.laitusneo.eschool.serviceImpl;

import com.laitusneo.eschool.dto.classmgmt.CreateClassRequest;
import com.laitusneo.eschool.dto.classmgmt.SchoolClassResponse;
import com.laitusneo.eschool.dto.classmgmt.UpdateClassRequest;
import com.laitusneo.eschool.entity.*;
import com.laitusneo.eschool.repository.*;
import com.laitusneo.eschool.service.SchoolClassService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class SchoolClassServiceImpl implements SchoolClassService {

    private final SchoolRepository schoolRepository;
    private final AcademicSessionRepository academicSessionRepository;
    private final SchoolClassRepository schoolClassRepository;

    public SchoolClassServiceImpl(SchoolRepository schoolRepository,
                                  AcademicSessionRepository academicSessionRepository,
                                  SchoolClassRepository schoolClassRepository) {
        this.schoolRepository = schoolRepository;
        this.academicSessionRepository = academicSessionRepository;
        this.schoolClassRepository = schoolClassRepository;
    }

    @Override
    public SchoolClassResponse createClass(String schoolId, CreateClassRequest request) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new EntityNotFoundException("School not found"));
        AcademicSession session = academicSessionRepository.findById(request.getSessionId())
                .orElseThrow(() -> new EntityNotFoundException("Academic session not found"));

        if (schoolClassRepository
                .findBySchoolAndAcademicSessionAndNameIgnoreCase(school, session, request.getName())
                .isPresent()) {
            throw new IllegalArgumentException("Class name already exists for session");
        }

        SchoolClass entity = SchoolClass.builder()
                .school(school)
                .academicSession(session)
                .name(request.getName())
                .code(request.getCode())
                .capacity(request.getCapacity())
                .description(request.getDescription())
                .build();

        entity = schoolClassRepository.save(entity);
        return map(entity);
    }

    @Override
    public SchoolClassResponse updateClass(String schoolId, String classId, UpdateClassRequest request) {
        SchoolClass entity = getScopedClassOrThrow(schoolId, classId);

        if (request.getName() != null && !request.getName().isBlank()) {
            entity.setName(request.getName());
        }
        if (request.getCode() != null) {
            entity.setCode(request.getCode());
        }
        if (request.getCapacity() != null) {
            entity.setCapacity(request.getCapacity());
        }
        if (request.getDescription() != null) {
            entity.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            entity.setStatus(SchoolClass.Status.valueOf(request.getStatus()));
        }

        return map(schoolClassRepository.save(entity));
    }

    @Override
    public void deleteClass(String schoolId, String classId) {
        SchoolClass entity = getScopedClassOrThrow(schoolId, classId);
        schoolClassRepository.delete(entity);
    }

    @Override
    public SchoolClassResponse getClassById(String schoolId, String classId) {
        return map(getScopedClassOrThrow(schoolId, classId));
    }

    @Override
    public List<SchoolClassResponse> listClasses(String schoolId, String sessionId) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new EntityNotFoundException("School not found"));
        AcademicSession session = academicSessionRepository.findById(sessionId)
                .orElseThrow(() -> new EntityNotFoundException("Academic session not found"));
        return schoolClassRepository.findBySchoolAndAcademicSession(school, session)
                .stream().map(this::map).collect(Collectors.toList());
    }

    private SchoolClass getScopedClassOrThrow(String schoolId, String classId) {
        SchoolClass entity = schoolClassRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found"));
        if (entity.getSchool() == null || entity.getSchool().getSchoolId() == null || !entity.getSchool().getSchoolId().equals(schoolId)) {
            throw new EntityNotFoundException("Class not found in school scope");
        }
        return entity;
    }

    private SchoolClassResponse map(SchoolClass entity) {
        return SchoolClassResponse.builder()
                .classId(entity.getClassId())
                .schoolId(entity.getSchool().getSchoolId())
                .sessionId(entity.getAcademicSession().getSessionId())
                .name(entity.getName())
                .code(entity.getCode())
                .capacity(entity.getCapacity())
                .description(entity.getDescription())
                .status(entity.getStatus().name())
                .build();
    }
}


