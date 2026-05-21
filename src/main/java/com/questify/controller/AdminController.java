package com.questify.controller;

import com.questify.dto.request.AdminStatusRequest;
import com.questify.dto.request.LoginRequest;
import com.questify.dto.response.ApplicantListResponse;
import com.questify.dto.response.LoginResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.Exam;
import com.questify.entity.SuperUser;
import com.questify.exception.ResourceNotFoundException;
import com.questify.exception.UnauthorizedException;
import com.questify.repository.ApplicationRepository;
import com.questify.security.JwtUtil;
import com.questify.service.AdminService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final ApplicationRepository applicationRepository;

    @PostMapping("/api/admin/login")
    public ResponseEntity<LoginResponse> adminLogin(@Valid @RequestBody LoginRequest request) {
        SuperUser admin = adminService.findAdmin(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("No such username found."));

        if (!passwordEncoder.matches(request.getPassword(), admin.getPassword())) {
            throw new UnauthorizedException("Incorrect password.");
        }

        JwtUtil.JwtToken jwtToken = jwtUtil.generateAdminToken(admin.getUsername());
        return ResponseEntity.ok(LoginResponse.builder()
                .token(jwtToken.token())
                .username(admin.getUsername())
                .redirectURL("/Index.html")
                .build());
    }

    @GetMapping("/applicant")
    public ResponseEntity<List<ApplicantListResponse>> getApplicants() {
        return ResponseEntity.ok(adminService.getUsersByType("Applicant"));
    }

    @GetMapping("/organizer")
    public ResponseEntity<List<ApplicantListResponse>> getOrganizers() {
        return ResponseEntity.ok(adminService.getUsersByType("Organizer"));
    }

    @GetMapping("/organization")
    public ResponseEntity<List<ApplicantListResponse>> getOrganizations() {
        return ResponseEntity.ok(adminService.getUsersByType("Organization"));
    }

    @GetMapping("/exam")
    public ResponseEntity<List<Map<String, Object>>> getExams() {
        List<Exam> exams = adminService.getAllExams();
        List<Map<String, Object>> result = exams.stream().map(e -> Map.<String, Object>of(
                "examID", e.getExamID(),
                "name", e.getName() != null ? e.getName() : "",
                "app_start_date", e.getAppStartDate() != null ? e.getAppStartDate().toString() : "",
                "exam_start_time", e.getExamStartTime() != null ? e.getExamStartTime().toString() : "",
                "exam_end_time", e.getExamEndTime() != null ? e.getExamEndTime().toString() : "",
                "status", e.getStatus() != null ? e.getStatus().name() : ""
        )).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/applications")
    public ResponseEntity<List<Map<String, Object>>> getApplications() {
        List<Map<String, Object>> result = applicationRepository.findAll().stream().map(a -> Map.<String, Object>of(
                "applicationID", a.getApplicationID(),
                "examID", a.getExamID(),
                "adhaarcard", a.getAdhaarcard() != null ? a.getAdhaarcard() : "",
                "feesstatus", a.getFeesstatus() != null ? a.getFeesstatus().name() : ""
        )).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @PostMapping("/status")
    public ResponseEntity<MessageResponse> updateUserStatus(@Valid @RequestBody AdminStatusRequest request) {
        adminService.updateUserStatus(request.getId(), request.getStatus());
        return ResponseEntity.ok(new MessageResponse("Status updated successfully!"));
    }
}
