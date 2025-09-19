package com.laitusneo.eschool.service;

import com.laitusneo.eschool.dto.classmgmt.CreateClassRequest;
import com.laitusneo.eschool.dto.classmgmt.SchoolClassResponse;
import com.laitusneo.eschool.dto.classmgmt.UpdateClassRequest;

import java.util.List;

public interface SchoolClassService {
    SchoolClassResponse createClass(String schoolId, CreateClassRequest request);
    SchoolClassResponse updateClass(String schoolId, String classId, UpdateClassRequest request);
    void deleteClass(String schoolId, String classId);
    SchoolClassResponse getClassById(String schoolId, String classId);
    List<SchoolClassResponse> listClasses(String schoolId, String sessionId);
}


