package com.questify.controller;

import com.questify.dto.request.CheckResultRequest;
import com.questify.dto.response.ApplicantResultResponse;
import com.questify.entity.User;
import com.questify.facade.ResultFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class ResultController {

    private final ResultFacade resultFacade;

    @GetMapping("/ApplicantResult")
    public ResponseEntity<List<ApplicantResultResponse>> getApplicantResult(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(resultFacade.getApplicantResult(user.getUserID()));
    }

    @PostMapping("/check-result")
    public ResponseEntity<List<Map<String, Object>>> checkResult(@Valid @RequestBody CheckResultRequest request) {
        return ResponseEntity.ok(resultFacade.checkResult(request.getExamid()));
    }
}
