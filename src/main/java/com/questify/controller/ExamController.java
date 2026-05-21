package com.questify.controller;

import com.questify.dto.request.*;
import com.questify.dto.response.ExamResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.User;
import com.questify.facade.ExamFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ExamController {

    private final ExamFacade examFacade;

    @PostMapping("/addExam")
    public ResponseEntity<Map<String, Object>> addExam(@Valid @RequestBody AddExamRequest request,
                                                        Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(examFacade.addExam(user.getUserID(), request));
    }

    @GetMapping("/api/exams")
    public ResponseEntity<List<ExamResponse>> getOrganizerExams(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(examFacade.getOrganizerExams(user.getUserID()));
    }

    @GetMapping("/api/stu/exams")
    public ResponseEntity<List<ExamResponse>> getStudentExams(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(examFacade.getStudentExams(user.getUserID()));
    }

    @PostMapping("/api/exams/myexam")
    public ResponseEntity<Map<String, Object>> getMyExam(@RequestBody Map<String, Long> body,
                                                          Authentication auth) {
        User user = (User) auth.getPrincipal();
        Long examId = body.get("examID");
        return ResponseEntity.ok(examFacade.getExam(user.getUserID(), examId));
    }

    @PostMapping("/updateExam")
    public ResponseEntity<MessageResponse> updateExam(@Valid @RequestBody UpdateExamRequest request,
                                                       Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(examFacade.updateExam(user.getUserID(), request));
    }

    @PostMapping("/delExam")
    public ResponseEntity<Map<String, Object>> deleteExam(@RequestBody Map<String, Long> body) {
        Long examId = body.get("examID");
        examFacade.deleteExam(examId);
        return ResponseEntity.ok(Map.of("redirectURL", "/api/exam", "message", "Exam deleted."));
    }

    @PostMapping("/api/exams/updatestatus")
    public ResponseEntity<MessageResponse> updateExamStatus(@Valid @RequestBody ExamStatusRequest request,
                                                             Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(examFacade.updateExamStatus(user.getUserID(), request));
    }

    @GetMapping("/CheckTest")
    public ResponseEntity<MessageResponse> checkTest(@RequestParam("examId") Long examId) {
        return ResponseEntity.ok(examFacade.checkTest(examId));
    }
}
