package com.questify.service;

import com.questify.entity.Exam;
import com.questify.enums.Department;

import java.time.LocalDate;
import java.util.List;

public interface ExamService {
    Exam save(Exam exam);
    Exam findById(Long id);
    List<Exam> findByOrganizerId(Long organizerId);
    List<Exam> findPendingByOrganizerId(Long organizerId);
    List<Exam> findApplicableExams(Department dept, LocalDate today);
    void updateStatus(Long id, String status);
    void markCompletedExams();
    int sumQuestionMarks(Long examId);
    void delete(Long examId);
}
