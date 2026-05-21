package com.questify.controller;

import com.questify.dto.request.OrgStatusRequest;
import com.questify.dto.response.DashboardDataResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.Application;
import com.questify.entity.User;
import com.questify.enums.AppStatus;
import com.questify.enums.UserType;
import com.questify.repository.ApplicationRepository;
import com.questify.repository.OrganizerOrganizationRepository;
import com.questify.repository.UserRepository;
import com.questify.service.ApplicationService;
import com.questify.service.ExamService;
import com.questify.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequiredArgsConstructor
public class OrganizerController {

    private final ApplicationService applicationService;
    private final ExamService examService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final OrganizerOrganizationRepository organizerOrgRepository;
    private final ApplicationRepository applicationRepository;

    @GetMapping("/api/dashboard-data")
    public ResponseEntity<DashboardDataResponse> getDashboardData(Authentication auth) {
        User user = (User) auth.getPrincipal();
        Long organizerId = user.getUserID();

        long totalStudents = userRepository.findByUsertype(UserType.Applicant).size();
        List<Application> orgApps = applicationService.findByOrganizerExams(organizerId);
        long studentsApplied = orgApps.size();
        long upcomingExams = examService.findByOrganizerId(organizerId).size();
        long pendingApprovals = orgApps.stream()
                .filter(a -> a.getAppstatus() != AppStatus.Active)
                .count();

        return ResponseEntity.ok(DashboardDataResponse.builder()
                .totalStudents(totalStudents)
                .studentsApplied(studentsApplied)
                .upcomingExams(upcomingExams)
                .pendingApprovals(pendingApprovals)
                .build());
    }

    @GetMapping("/organapplicant")
    public ResponseEntity<List<Map<String, Object>>> getOrganizerApplicants() {
        List<Object[]> rows = applicationRepository.findAllApplicantsWithDetails();
        List<Map<String, Object>> result = rows.stream().map(row -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("PersonalID", row[0]);
            m.put("id", row[1]);
            m.put("applicantf_name", row[2]);
            m.put("applicantl_name", row[3]);
            m.put("name", row[4]);
            m.put("adhaarcard", row[5]);
            m.put("feestatus", row[6]);
            m.put("appstatus", row[7]);
            m.put("attendance", row[8]);
            return m;
        }).collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/organapplicant/{organizerId}")
    public ResponseEntity<List<Map<String, Object>>> getOrganizerApplicantsByOrg(
            @PathVariable Long organizerId) {

        List<Application> apps = applicationService.findByOrganizerExams(organizerId);
        List<Map<String, Object>> result = apps.stream().map(app -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("PersonalID", app.getPersonalID());
            m.put("id", app.getApplicationID());
            m.put("adhaarcard", app.getAdhaarcard());
            m.put("feestatus", app.getFeesstatus());
            m.put("appstatus", app.getAppstatus());
            m.put("attendance", app.getAttendance());
            // Load applicant name from user
            try {
                User u = userService.findById(app.getApplicationID());
                m.put("applicantf_name", u.getFirstname());
                m.put("applicantl_name", u.getLastname());
            } catch (Exception ignored) {}
            return m;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    @PostMapping("/orgstatus")
    public ResponseEntity<MessageResponse> updateApplicationStatus(@Valid @RequestBody OrgStatusRequest request) {
        applicationService.updateStatus(request.getEname(), AppStatus.valueOf(request.getStatus()));
        return ResponseEntity.ok(new MessageResponse("Status updated successfully!"));
    }

    @GetMapping("/getExamIds")
    public ResponseEntity<List<Map<String, Object>>> getExamIds(Authentication auth) {
        User user = (User) auth.getPrincipal();
        List<Map<String, Object>> result = examService.findByOrganizerId(user.getUserID()).stream()
                .map(e -> Map.<String, Object>of("examID", e.getExamID()))
                .collect(Collectors.toList());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/getOrganizer")
    public ResponseEntity<List<Map<String, Object>>> getOrganizers(Authentication auth) {
        User user = (User) auth.getPrincipal();
        Long organizationId = user.getUserID();

        List<Map<String, Object>> organizers = organizerOrgRepository
                .findByOrganizationId(organizationId).stream()
                .map(oo -> {
                    Map<String, Object> m = new LinkedHashMap<>();
                    try {
                        User organizer = userService.findById(oo.getId().getOrganizerID());
                        m.put("organizerID", organizer.getUserID());
                        m.put("organizerName", organizer.getUsername());
                        m.put("organizerEmail", organizer.getEmail());
                        m.put("organizerPhone", organizer.getMobile());
                    } catch (Exception ignored) {}
                    return m;
                }).collect(Collectors.toList());

        return ResponseEntity.ok(organizers);
    }
}
