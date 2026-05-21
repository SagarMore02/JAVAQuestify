package com.questify.repository;

import com.questify.entity.Attempt;
import com.questify.enums.AnswerOption;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    Optional<Attempt> findByExamIdAndQuestionIdAndApplicationId(Long examId, Long questionId, Long applicationId);
    List<Attempt> findByExamIdAndApplicationId(Long examId, Long applicationId);
    void deleteByExamId(Long examId);

    @Modifying
    @Query("UPDATE Attempt a SET a.selectedOption = :option WHERE a.examId = :examId AND a.questionId = :qId AND a.applicationId = :appId")
    int updateSelectedOption(@Param("examId") Long examId, @Param("qId") Long qId, @Param("appId") Long appId, @Param("option") AnswerOption option);
}
