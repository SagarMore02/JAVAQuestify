package com.questify.facade;

import com.questify.dto.request.*;
import com.questify.dto.response.ExamResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.Exam;
import com.questify.entity.User;
import com.questify.enums.Department;
import com.questify.exception.BadRequestException;
import com.questify.exception.ResourceNotFoundException;
import com.questify.service.ExamService;
import com.questify.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ExamFacadeImpl implements ExamFacade {

    private final ExamService examService;
    private final UserService userService;

    @Override
    @Transactional
    public Map<String, Object> addExam(Long organizerId, AddExamRequest request) {
        Exam exam = new Exam();
        exam.setOrganizerID(organizerId);
        exam.setName(request.getExamTitle());
        exam.setAppStartDate(LocalDate.parse(request.getAppStartDate()));
        exam.setAppEndDate(LocalDate.parse(request.getAppEndDate()));
        exam.setExamStartDate(LocalDate.parse(request.getExamStartDate()));
        exam.setExamEndDate(LocalDate.parse(request.getExamEndDate()));
        exam.setExamStartTime(LocalTime.parse(request.getExamStartTime()));
        exam.setExamEndTime(LocalTime.parse(request.getExamEndTime()));
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setFees(request.getFees());
        exam.setSyllabus(request.getSyllabus());
        exam.setDepartment(Department.fromValue(request.getDept()));
        exam.setStatus(com.questify.enums.ExamStatus.Pending);

        Exam saved = examService.save(exam);

        Map<String, Object> response = new HashMap<>();
        response.put("ExamID", saved.getExamID());
        response.put("message", "Registration successful!");
        response.put("redirectURL", "/SetTest");
        return response;
    }

    @Override
    public List<ExamResponse> getOrganizerExams(Long organizerId) {
        return examService.findPendingByOrganizerId(organizerId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Object> getExam(Long organizerId, Long examId) {
        Exam exam = examService.findById(examId);
        if (!exam.getOrganizerID().equals(organizerId)) {
            throw new BadRequestException("Exam not found for this organizer.");
        }

        LocalDateTime fiveMinBeforeExam = LocalDateTime.of(exam.getExamStartDate(), exam.getExamStartTime())
                .minusMinutes(5);
        if (LocalDateTime.now().isAfter(fiveMinBeforeExam)) {
            return Map.of("success", false, "message", "Exam is live and cannot be edited.");
        }

        return Map.of("success", true, "data", List.of(toRawMap(exam)));
    }

    @Override
    @Transactional
    public MessageResponse updateExam(Long organizerId, UpdateExamRequest request) {
        Exam exam = examService.findById(request.getExamId());
        if (!exam.getOrganizerID().equals(organizerId)) {
            throw new BadRequestException("Exam not found for this organizer.");
        }

        exam.setName(request.getName());
        exam.setAppStartDate(LocalDate.parse(request.getAppStartDate()));
        exam.setAppEndDate(LocalDate.parse(request.getAppEndDate()));
        exam.setExamStartDate(LocalDate.parse(request.getExamStartDate()));
        // Node.js sets exam_end_date = exam_start_date
        exam.setExamEndDate(LocalDate.parse(request.getExamStartDate()));
        exam.setExamStartTime(LocalTime.parse(request.getExamStartTime()));
        exam.setExamEndTime(LocalTime.parse(request.getExamEndTime()));
        exam.setTotalMarks(request.getTotalMarks());
        exam.setPassingMarks(request.getPassingMarks());
        exam.setFees(request.getFees());
        exam.setSyllabus(request.getSyllabus());
        exam.setDepartment(Department.fromValue(request.getDept()));
        examService.save(exam);

        return new MessageResponse("Exam updated successfully!");
    }

    @Override
    @Transactional
    public MessageResponse deleteExam(Long examId) {
        examService.delete(examId);
        return new MessageResponse("Exam deleted successfully!");
    }

    @Override
    @Transactional
    public MessageResponse updateExamStatus(Long organizerId, ExamStatusRequest request) {
        Exam exam = examService.findById(request.getExamID());
        if (!exam.getOrganizerID().equals(organizerId)) {
            throw new BadRequestException("Exam not found for this organizer.");
        }
        examService.updateStatus(exam.getExamID(), request.getStatus());
        return new MessageResponse("Status updated.");
    }

    @Override
    public MessageResponse checkTest(Long examId) {
        Exam exam = examService.findById(examId);
        int questionTotal = examService.sumQuestionMarks(examId);

        if (exam.getTotalMarks() > questionTotal) {
            throw new BadRequestException("Exam Marks are less than Question Total Marks, Exam cannot be created!");
        }

        if (questionTotal == 0) {
            throw new BadRequestException("Please Add at least one question");
        }

        return new MessageResponse("There are Values");
    }

    @Override
    public List<ExamResponse> getStudentExams(Long userId) {
        User user = userService.findById(userId);
        Department dept = user.getDepartment() != null ? user.getDepartment() : Department.NA;
        return examService.findApplicableExams(dept, LocalDate.now()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    private ExamResponse toResponse(Exam exam) {
        return ExamResponse.builder()
                .examID(exam.getExamID())
                .organizerID(exam.getOrganizerID())
                .name(exam.getName())
                .appStartDate(exam.getAppStartDate() != null ? exam.getAppStartDate().toString() : null)
                .appEndDate(exam.getAppEndDate() != null ? exam.getAppEndDate().toString() : null)
                .examStartDate(exam.getExamStartDate() != null ? exam.getExamStartDate().toString() : null)
                .examEndDate(exam.getExamEndDate() != null ? exam.getExamEndDate().toString() : null)
                .examStartTime(exam.getExamStartTime() != null ? exam.getExamStartTime().toString() : null)
                .examEndTime(exam.getExamEndTime() != null ? exam.getExamEndTime().toString() : null)
                .totalMarks(exam.getTotalMarks())
                .passingMarks(exam.getPassingMarks())
                .status(exam.getStatus() != null ? exam.getStatus().name() : null)
                .fees(exam.getFees())
                .syllabus(exam.getSyllabus())
                .department(exam.getDepartment() != null ? exam.getDepartment().getValue() : null)
                .timestamp(exam.getTimestamp() != null ? exam.getTimestamp().toString() : null)
                .build();
    }

    private Map<String, Object> toRawMap(Exam exam) {
        Map<String, Object> map = new HashMap<>();
        map.put("examID", exam.getExamID());
        map.put("organizerID", exam.getOrganizerID());
        map.put("name", exam.getName());
        map.put("app_start_date", exam.getAppStartDate());
        map.put("app_end_date", exam.getAppEndDate());
        map.put("exam_start_date", exam.getExamStartDate());
        map.put("exam_end_date", exam.getExamEndDate());
        map.put("exam_start_time", exam.getExamStartTime());
        map.put("exam_end_time", exam.getExamEndTime());
        map.put("total_marks", exam.getTotalMarks());
        map.put("passing_marks", exam.getPassingMarks());
        map.put("fees", exam.getFees());
        map.put("syllabus", exam.getSyllabus());
        map.put("status", exam.getStatus());
        map.put("Department", exam.getDepartment() != null ? exam.getDepartment().getValue() : null);
        return map;
    }
}
