package com.questify.repository;

import com.questify.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface QuestionRepository extends JpaRepository<Question, Long> {
    List<Question> findByExamId(Long examId);
    void deleteByExamId(Long examId);

    @Modifying
    @Query("UPDATE Exam e SET e.passingMarks = :marks WHERE e.examID = :examId")
    int updatePassingMarks(@Param("examId") Long examId, @Param("marks") int marks);
}
