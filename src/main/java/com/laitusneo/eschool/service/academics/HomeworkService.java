package com.laitusneo.eschool.service.academics;

import com.laitusneo.eschool.dto.academics.HomeworkDtos;
import com.laitusneo.eschool.dto.academics.HomeworkSubmissionDtos;

import java.time.LocalDate;
import java.util.List;

public interface HomeworkService {
    HomeworkDtos.HomeworkResponse assignHomework(String requesterSchoolId, String teacherId, HomeworkDtos.AssignHomeworkRequest request);
    HomeworkDtos.HomeworkResponse updateHomework(String requesterSchoolId, String teacherId, String homeworkId, HomeworkDtos.UpdateHomeworkRequest request);
    void closeHomework(String requesterSchoolId, String teacherId, String homeworkId);
    List<HomeworkDtos.HomeworkResponse> listHomeworkForClass(String requesterSchoolId, String classId, String sectionId);
    List<HomeworkDtos.HomeworkResponse> listHomeworkForTeacher(String requesterSchoolId, String teacherId);
    List<HomeworkDtos.HomeworkResponse> listHomeworkByDate(String requesterSchoolId, LocalDate start, LocalDate end);

    HomeworkSubmissionDtos.HomeworkSubmissionResponse submitHomework(String requesterSchoolId, HomeworkSubmissionDtos.SubmitHomeworkRequest request);
    HomeworkSubmissionDtos.HomeworkSubmissionResponse reviewSubmission(String requesterSchoolId, String teacherId, String submissionId, HomeworkSubmissionDtos.ReviewSubmissionRequest request);
    List<HomeworkSubmissionDtos.HomeworkSubmissionResponse> listSubmissions(String requesterSchoolId, String homeworkId);
}


