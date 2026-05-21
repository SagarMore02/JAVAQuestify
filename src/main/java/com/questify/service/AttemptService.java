package com.questify.service;

import com.questify.entity.Attempt;
import com.questify.enums.AnswerOption;

import java.util.List;
import java.util.Optional;

public interface AttemptService {
    void saveOrUpdate(Long examId, Long questionId, Long applicationId, AnswerOption selectedOption);
    List<Attempt> findByExamAndUser(Long examId, Long userId);
    Optional<Attempt> findAttempt(Long examId, Long questionId, Long applicationId);
}
