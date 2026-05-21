package com.questify.service;

import com.questify.entity.Application;
import com.questify.entity.Exam;
import com.questify.enums.AppStatus;
import com.questify.enums.AttendanceStatus;

import java.util.List;
import java.util.Optional;

public interface ApplicationService {
    Application save(Application app);
    Optional<Application> findByExamAndUser(Long examId, Long userId);
    boolean exists(Long examId, Long userId);
    List<Application> findByUserId(Long userId);
    List<Exam> findAppliedExams(Long userId);
    List<Application> findPendingByUserId(Long userId);
    List<Application> findByOrganizerExams(Long organizerId);
    void updateStatus(Long personalId, AppStatus status);
    void updateAttendance(Long examId, Long userId, AttendanceStatus attendance);
}
