package com.questify.service;

import com.questify.entity.Attempt;
import com.questify.enums.AnswerOption;
import com.questify.repository.AttemptRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AttemptServiceImpl implements AttemptService {

    private final AttemptRepository attemptRepository;

    @Override
    @Transactional
    public void saveOrUpdate(Long examId, Long questionId, Long applicationId, AnswerOption selectedOption) {
        Optional<Attempt> existing = attemptRepository.findByExamIdAndQuestionIdAndApplicationId(
                examId, questionId, applicationId);
        if (existing.isPresent()) {
            attemptRepository.updateSelectedOption(examId, questionId, applicationId, selectedOption);
        } else {
            Attempt attempt = new Attempt();
            attempt.setExamID(examId);
            attempt.setQuestionID(questionId);
            attempt.setApplicationID(applicationId);
            attempt.setSelectedOption(selectedOption);
            attemptRepository.save(attempt);
        }
    }

    @Override
    public List<Attempt> findByExamAndUser(Long examId, Long userId) {
        return attemptRepository.findByExamIdAndApplicationId(examId, userId);
    }

    @Override
    public Optional<Attempt> findAttempt(Long examId, Long questionId, Long applicationId) {
        return attemptRepository.findByExamIdAndQuestionIdAndApplicationId(examId, questionId, applicationId);
    }
}
