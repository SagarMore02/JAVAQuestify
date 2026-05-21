package com.questify.facade;

import com.questify.dto.request.*;
import com.questify.dto.response.ExamResponse;
import com.questify.dto.response.MessageResponse;

import java.util.List;
import java.util.Map;

public interface ExamFacade {
    Map<String, Object> addExam(Long organizerId, AddExamRequest request);
    List<ExamResponse> getOrganizerExams(Long organizerId);
    Map<String, Object> getExam(Long organizerId, Long examId);
    MessageResponse updateExam(Long organizerId, UpdateExamRequest request);
    MessageResponse deleteExam(Long examId);
    MessageResponse updateExamStatus(Long organizerId, ExamStatusRequest request);
    MessageResponse checkTest(Long examId);
    List<ExamResponse> getStudentExams(Long userId);
}
