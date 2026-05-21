package com.questify.controller;

import com.questify.dto.request.ApplyExamRequest;
import com.questify.dto.request.InsertAttemptRequest;
import com.questify.dto.request.SubmitTestRequest;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.User;
import com.questify.facade.ApplicationFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationFacade applicationFacade;

    @PostMapping("/api/exams/apply")
    public ResponseEntity<MessageResponse> applyExam(@Valid @RequestBody ApplyExamRequest request,
                                                      Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.applyExam(user.getUserID(), request));
    }

    @GetMapping("/getappliedTest")
    public ResponseEntity<List<Map<String, Object>>> getAppliedTests(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.getAppliedTests(user.getUserID()));
    }

    // Validation endpoint called via fetch before window.open for the exam
    @GetMapping("/api/start-exam")
    public ResponseEntity<MessageResponse> validateStartExam(@RequestParam("examID") Long examId,
                                                              Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.validateStartExam(user.getUserID(), examId));
    }

    @PostMapping("/get-questions")
    public ResponseEntity<Map<String, Object>> getQuestions(@RequestBody Map<String, Long> body,
                                                             Authentication auth) {
        User user = (User) auth.getPrincipal();
        Long examId = body.get("examId");
        return ResponseEntity.ok(applicationFacade.getQuestions(user.getUserID(), examId));
    }

    @PostMapping("/InsertAttempt")
    public ResponseEntity<MessageResponse> insertAttempt(@Valid @RequestBody InsertAttemptRequest request,
                                                          Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.insertAttempt(user.getUserID(), request));
    }

    @PostMapping("/submitTest")
    public ResponseEntity<MessageResponse> submitTest(@Valid @RequestBody SubmitTestRequest request,
                                                       Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.submitTest(user.getUserID(), request));
    }

    @GetMapping("/notice/exams")
    public ResponseEntity<List<Map<String, Object>>> noticeExams(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(applicationFacade.getNoticeExams(user.getUserID()));
    }
}
