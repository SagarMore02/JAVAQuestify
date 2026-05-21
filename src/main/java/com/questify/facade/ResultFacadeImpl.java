package com.questify.facade;

import com.questify.dto.response.ApplicantResultResponse;
import com.questify.entity.Application;
import com.questify.entity.Attempt;
import com.questify.entity.Exam;
import com.questify.entity.Question;
import com.questify.enums.AnswerOption;
import com.questify.enums.AttendanceStatus;
import com.questify.exception.ResourceNotFoundException;
import com.questify.repository.ApplicationRepository;
import com.questify.repository.AttemptRepository;
import com.questify.repository.ExamRepository;
import com.questify.repository.QuestionRepository;
import com.questify.service.ResultService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ResultFacadeImpl implements ResultFacade {

    private final ResultService resultService;
    private final ExamRepository examRepository;
    private final ApplicationRepository applicationRepository;
    private final AttemptRepository attemptRepository;
    private final QuestionRepository questionRepository;

    @Override
    public List<ApplicantResultResponse> getApplicantResult(Long userId) {
        return resultService.getResultsForApplicant(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Map<String, Object>> checkResult(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        List<Question> questions = questionRepository.findByExamId(examId);
        List<Attempt> allAttempts = attemptRepository.findAll().stream()
                .filter(a -> a.getExamID().equals(examId))
                .collect(Collectors.toList());

        if (allAttempts.isEmpty()) {
            throw new ResourceNotFoundException("No attempts found for this exam");
        }

        // Group by applicationID and compute scores
        Map<Long, Integer> scoreMap = new HashMap<>();
        Map<Long, AnswerOption> answerKeyMap = questions.stream()
                .collect(Collectors.toMap(Question::getQuestionID, Question::getAnswerKey));
        Map<Long, Integer> marksMap = questions.stream()
                .collect(Collectors.toMap(Question::getQuestionID, Question::getQuestionMarks));

        for (Attempt attempt : allAttempts) {
            AnswerOption correct = answerKeyMap.get(attempt.getQuestionID());
            if (correct != null && correct == attempt.getSelectedOption()) {
                scoreMap.merge(attempt.getApplicationID(), marksMap.getOrDefault(attempt.getQuestionID(), 0), Integer::sum);
            } else {
                scoreMap.putIfAbsent(attempt.getApplicationID(), 0);
            }
        }

        return scoreMap.entrySet().stream().map(entry -> {
            Long appId = entry.getKey();
            int score = entry.getValue();
            String status = score >= exam.getPassingMarks() ? "Passed" : "Failed";

            Map<String, Object> result = new LinkedHashMap<>();
            result.put("applicationID", appId);
            result.put("examid", examId);
            result.put("totalScore", score);
            result.put("passingMarks", exam.getPassingMarks());
            result.put("totalMarks", exam.getTotalMarks());
            result.put("status", status);
            return result;
        }).collect(Collectors.toList());
    }
}
