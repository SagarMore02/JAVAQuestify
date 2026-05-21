package com.questify.service;

import com.questify.dto.response.ApplicantResultResponse;
import com.questify.entity.Application;
import com.questify.entity.Attempt;
import com.questify.entity.Exam;
import com.questify.entity.Question;
import com.questify.entity.User;
import com.questify.enums.AnswerOption;
import com.questify.enums.AttendanceStatus;
import com.questify.repository.ApplicationRepository;
import com.questify.repository.AttemptRepository;
import com.questify.repository.ExamRepository;
import com.questify.repository.QuestionRepository;
import com.questify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResultServiceImpl implements ResultService {

    private final ApplicationRepository applicationRepository;
    private final AttemptRepository attemptRepository;
    private final QuestionRepository questionRepository;
    private final ExamRepository examRepository;
    private final UserRepository userRepository;

    @Override
    public List<ApplicantResultResponse> getResultsForApplicant(Long userId) {
        List<Application> apps = applicationRepository.findByApplicationIdNotPending(userId);
        User user = userRepository.findById(userId).orElse(null);
        List<ApplicantResultResponse> results = new ArrayList<>();

        for (Application app : apps) {
            Exam exam = examRepository.findById(app.getExamID()).orElse(null);
            if (exam == null) continue;

            int score = calculateScore(app.getExamID(), userId);
            String status = score >= exam.getPassingMarks() ? "Passed" : "Failed";

            results.add(ApplicantResultResponse.builder()
                    .personalID(app.getPersonalID())
                    .applicationID(userId)
                    .applicantName(user != null ? user.getFirstname() : "")
                    .applicantLastname(user != null ? user.getLastname() : "")
                    .examID(exam.getExamID())
                    .examName(exam.getName())
                    .marksObtained(score)
                    .totalMarks(exam.getTotalMarks())
                    .passingMarks(exam.getPassingMarks())
                    .status(status)
                    .build());
        }
        return results;
    }

    @Override
    public List<ApplicantResultResponse> getResultsForExam(Long examId) {
        Exam exam = examRepository.findById(examId).orElse(null);
        if (exam == null) return List.of();

        List<Application> allApps = applicationRepository.findAll().stream()
                .filter(a -> a.getExamID().equals(examId) && a.getAttendance() == AttendanceStatus.Present)
                .collect(Collectors.toList());

        List<ApplicantResultResponse> results = new ArrayList<>();
        for (Application app : allApps) {
            int score = calculateScore(examId, app.getApplicationID());
            String status = score >= exam.getPassingMarks() ? "Passed" : "Failed";

            results.add(ApplicantResultResponse.builder()
                    .personalID(app.getPersonalID())
                    .applicationID(app.getApplicationID())
                    .examID(examId)
                    .examName(exam.getName())
                    .marksObtained(score)
                    .totalMarks(exam.getTotalMarks())
                    .passingMarks(exam.getPassingMarks())
                    .status(status)
                    .build());
        }
        return results;
    }

    private int calculateScore(Long examId, Long userId) {
        List<Question> questions = questionRepository.findByExamId(examId);
        List<Attempt> attempts = attemptRepository.findByExamIdAndApplicationId(examId, userId);

        Map<Long, AnswerOption> selectedMap = attempts.stream()
                .collect(Collectors.toMap(Attempt::getQuestionID, Attempt::getSelectedOption));

        int score = 0;
        for (Question q : questions) {
            AnswerOption selected = selectedMap.get(q.getQuestionID());
            if (selected != null && selected == q.getAnswerKey()) {
                score += q.getQuestionMarks();
            }
        }
        return score;
    }
}
