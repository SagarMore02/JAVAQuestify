package com.questify.service;

import com.questify.entity.Exam;
import com.questify.enums.Department;
import com.questify.enums.ExamStatus;
import com.questify.exception.ResourceNotFoundException;
import com.questify.repository.AttemptRepository;
import com.questify.repository.ExamRepository;
import com.questify.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExamServiceImpl implements ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;
    private final AttemptRepository attemptRepository;

    @Override
    @Transactional
    public Exam save(Exam exam) {
        return examRepository.save(exam);
    }

    @Override
    public Exam findById(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id: " + id));
    }

    @Override
    public List<Exam> findByOrganizerId(Long organizerId) {
        return examRepository.findByOrganizerId(organizerId);
    }

    @Override
    @Transactional
    public List<Exam> findPendingByOrganizerId(Long organizerId) {
        markCompletedExams();
        return examRepository.findPendingByOrganizerId(organizerId);
    }

    @Override
    public List<Exam> findApplicableExams(Department dept, LocalDate today) {
        return examRepository.findApplicableExams(dept, today);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, String status) {
        examRepository.updateStatus(id, ExamStatus.valueOf(status));
    }

    @Override
    @Transactional
    public void markCompletedExams() {
        examRepository.markCompletedExams(LocalDate.now());
    }

    @Override
    public int sumQuestionMarks(Long examId) {
        return examRepository.sumQuestionMarks(examId);
    }

    @Override
    @Transactional
    public void delete(Long examId) {
        attemptRepository.deleteByExamId(examId);
        questionRepository.deleteByExamId(examId);
        examRepository.deleteById(examId);
    }
}
