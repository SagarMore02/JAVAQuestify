package com.questify.service;

import com.questify.entity.Question;
import com.questify.exception.ResourceNotFoundException;
import com.questify.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class QuestionServiceImpl implements QuestionService {

    private final QuestionRepository questionRepository;

    @Override
    @Transactional
    public Question save(Question question) {
        return questionRepository.save(question);
    }

    @Override
    public Question findById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Question not found: " + id));
    }

    @Override
    public List<Question> findByExamId(Long examId) {
        return questionRepository.findByExamId(examId);
    }

    @Override
    @Transactional
    public void delete(Long questionId) {
        questionRepository.deleteById(questionId);
    }

    @Override
    @Transactional
    public void updatePassingMarks(Long examId, int passingMarks) {
        questionRepository.updatePassingMarks(examId, passingMarks);
    }
}
