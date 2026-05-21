package com.questify.facade;

import com.questify.dto.response.ApplicantResultResponse;

import java.util.List;
import java.util.Map;

public interface ResultFacade {
    List<ApplicantResultResponse> getApplicantResult(Long userId);
    List<Map<String, Object>> checkResult(Long examId);
}
