package com.questify.service;

import com.questify.entity.Question;

import java.util.List;

public interface QuestionService {
    Question save(Question question);
    Question findById(Long id);
    List<Question> findByExamId(Long examId);
    void delete(Long questionId);
    void updatePassingMarks(Long examId, int passingMarks);
}
