package com.questify.service;

import com.questify.entity.Application;
import com.questify.entity.Exam;
import com.questify.enums.AppStatus;
import com.questify.enums.AttendanceStatus;
import com.questify.repository.ApplicationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;

    @Override
    @Transactional
    public Application save(Application app) {
        return applicationRepository.save(app);
    }

    @Override
    public Optional<Application> findByExamAndUser(Long examId, Long userId) {
        return applicationRepository.findByExamIdAndApplicationId(examId, userId);
    }

    @Override
    public boolean exists(Long examId, Long userId) {
        return applicationRepository.existsByExamIdAndApplicationId(examId, userId);
    }

    @Override
    public List<Application> findByUserId(Long userId) {
        return applicationRepository.findByApplicationId(userId);
    }

    @Override
    public List<Exam> findAppliedExams(Long userId) {
        return applicationRepository.findAppliedExams(userId);
    }

    @Override
    public List<Application> findPendingByUserId(Long userId) {
        return applicationRepository.findPendingByApplicationId(userId);
    }

    @Override
    public List<Application> findByOrganizerExams(Long organizerId) {
        return applicationRepository.findByOrganizerExams(organizerId);
    }

    @Override
    @Transactional
    public void updateStatus(Long personalId, AppStatus status) {
        applicationRepository.updateAppStatus(personalId, status);
    }

    @Override
    @Transactional
    public void updateAttendance(Long examId, Long userId, AttendanceStatus attendance) {
        applicationRepository.updateAttendance(examId, userId, attendance);
    }
}
