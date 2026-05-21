package com.questify.facade;

import com.questify.dto.request.ApplyExamRequest;
import com.questify.dto.request.InsertAttemptRequest;
import com.questify.dto.request.SubmitTestRequest;
import com.questify.dto.response.MessageResponse;

import java.util.List;
import java.util.Map;

public interface ApplicationFacade {
    MessageResponse applyExam(Long userId, ApplyExamRequest request);
    List<Map<String, Object>> getAppliedTests(Long userId);
    MessageResponse validateStartExam(Long userId, Long examId);
    Map<String, Object> getQuestions(Long userId, Long examId);
    MessageResponse insertAttempt(Long userId, InsertAttemptRequest request);
    MessageResponse submitTest(Long userId, SubmitTestRequest request);
    List<Map<String, Object>> getNoticeExams(Long userId);
}
