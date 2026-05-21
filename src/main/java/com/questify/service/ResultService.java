package com.questify.service;

import com.questify.dto.response.ApplicantResultResponse;

import java.util.List;

public interface ResultService {
    List<ApplicantResultResponse> getResultsForApplicant(Long userId);
    List<ApplicantResultResponse> getResultsForExam(Long examId);
}
