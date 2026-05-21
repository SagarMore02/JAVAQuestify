package com.questify.facade;

import com.questify.dto.request.ApplyExamRequest;
import com.questify.dto.request.InsertAttemptRequest;
import com.questify.dto.request.SubmitTestRequest;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.Application;
import com.questify.entity.Exam;
import com.questify.entity.Question;
import com.questify.enums.AnswerOption;
import com.questify.enums.AppStatus;
import com.questify.enums.AttendanceStatus;
import com.questify.enums.FeeStatus;
import com.questify.exception.BadRequestException;
import com.questify.exception.ConflictException;
import com.questify.service.ApplicationService;
import com.questify.service.AttemptService;
import com.questify.service.ExamService;
import com.questify.service.QuestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ApplicationFacadeImpl implements ApplicationFacade {

    private final ApplicationService applicationService;
    private final ExamService examService;
    private final QuestionService questionService;
    private final AttemptService attemptService;

    @Override
    @Transactional
    public MessageResponse applyExam(Long userId, ApplyExamRequest request) {
        if (applicationService.exists(request.getExamID(), userId)) {
            throw new ConflictException("You Have Already Applied For this Exam");
        }

        Application app = new Application();
        app.setApplicationID(userId);
        app.setExamID(request.getExamID());
        app.setAdhaarcard(request.getAdcard());
        app.setFeesstatus(FeeStatus.Pending);
        app.setAppstatus(AppStatus.Pending);
        app.setAttendance(AttendanceStatus.Pending);
        app.setMarks(0);
        applicationService.save(app);

        return new MessageResponse("Application successful");
    }

    @Override
    public List<Map<String, Object>> getAppliedTests(Long userId) {
        List<Application> pending = applicationService.findPendingByUserId(userId);
        return pending.stream()
                .map(app -> {
                    Exam exam = examService.findById(app.getExamID());
                    return toExamMap(exam);
                })
                .collect(Collectors.toList());
    }

    @Override
    public MessageResponse validateStartExam(Long userId, Long examId) {
        Application app = applicationService.findByExamAndUser(examId, userId)
                .orElseThrow(() -> new BadRequestException("Application not found for this exam."));

        if (app.getAppstatus() != AppStatus.Active) {
            throw new BadRequestException("Application not approved.");
        }
        if (app.getAttendance() == AttendanceStatus.Present) {
            throw new BadRequestException("You have already taken this exam.");
        }

        return new MessageResponse("ok");
    }

    @Override
    public Map<String, Object> getQuestions(Long userId, Long examId) {
        Application app = applicationService.findByExamAndUser(examId, userId)
                .orElseThrow(() -> new BadRequestException("Application not found for this exam."));

        if (app.getAppstatus() != AppStatus.Active) {
            throw new BadRequestException("Application not approved.");
        }

        Exam exam = examService.findById(examId);
        List<Question> questions = questionService.findByExamId(examId);

        if (questions.isEmpty()) {
            throw new BadRequestException("No questions found for this exam.");
        }

        List<Map<String, Object>> questionList = questions.stream().map(q -> {
            Map<String, Object> qMap = new LinkedHashMap<>();
            qMap.put("id", q.getQuestionID());
            qMap.put("question", q.getQuestion());
            qMap.put("options", Arrays.asList(q.getOptionA(), q.getOptionB(), q.getOptionC(),
                    q.getOptionD(), q.getOptionE(), q.getOptionF()));
            return qMap;
        }).collect(Collectors.toList());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("examId", examId);
        response.put("questions", questionList);
        response.put("exam_end_time", exam.getExamEndTime() != null ? exam.getExamEndTime().toString() : null);
        return response;
    }

    @Override
    @Transactional
    public MessageResponse insertAttempt(Long userId, InsertAttemptRequest request) {
        Application app = applicationService.findByExamAndUser(request.getExamId(), userId)
                .orElseThrow(() -> new BadRequestException("Application not found."));

        if (app.getAttendance() == AttendanceStatus.Present) {
            throw new BadRequestException("Exam is Over!!");
        }

        AnswerOption option = AnswerOption.valueOf(request.getSelAnswer());
        attemptService.saveOrUpdate(request.getExamId(), request.getQuestionId(), userId, option);

        return new MessageResponse("Attempted");
    }

    @Override
    @Transactional
    public MessageResponse submitTest(Long userId, SubmitTestRequest request) {
        applicationService.updateAttendance(request.getExamId(), userId, AttendanceStatus.Present);
        return new MessageResponse("Attempted");
    }

    @Override
    public List<Map<String, Object>> getNoticeExams(Long userId) {
        return applicationService.findAppliedExams(userId).stream()
                .map(this::toExamMap)
                .collect(Collectors.toList());
    }

    private Map<String, Object> toExamMap(Exam exam) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("examID", exam.getExamID());
        map.put("organizerID", exam.getOrganizerID());
        map.put("name", exam.getName());
        map.put("app_start_date", exam.getAppStartDate());
        map.put("app_end_date", exam.getAppEndDate());
        map.put("exam_start_time", exam.getExamStartTime());
        map.put("exam_start_date", exam.getExamStartDate());
        map.put("exam_end_date", exam.getExamEndDate());
        map.put("exam_end_time", exam.getExamEndTime());
        map.put("total_marks", exam.getTotalMarks());
        map.put("passing_marks", exam.getPassingMarks());
        map.put("status", exam.getStatus());
        map.put("fees", exam.getFees());
        map.put("syllabus", exam.getSyllabus());
        map.put("Department", exam.getDepartment() != null ? exam.getDepartment().getValue() : null);
        map.put("timestamp", exam.getTimestamp());
        return map;
    }
}
