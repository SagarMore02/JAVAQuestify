package com.questify.repository;

import com.questify.entity.Exam;
import com.questify.enums.Department;
import com.questify.enums.ExamStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {
    List<Exam> findByOrganizerId(Long organizerId);

    @Query("SELECT e FROM Exam e WHERE e.organizerId = :organizerId AND e.status != 'Completed'")
    List<Exam> findPendingByOrganizerId(@Param("organizerId") Long organizerId);

    @Query("SELECT e FROM Exam e WHERE e.department = :dept AND e.appStartDate <= :today AND e.appEndDate >= :today")
    List<Exam> findApplicableExams(@Param("dept") Department dept, @Param("today") LocalDate today);

    @Modifying
    @Query("UPDATE Exam e SET e.status = :status WHERE e.examID = :id")
    int updateStatus(@Param("id") Long id, @Param("status") ExamStatus status);

    @Modifying
    @Query("UPDATE Exam e SET e.status = 'Completed' WHERE e.examEndDate < :today AND e.status = 'Pending'")
    int markCompletedExams(@Param("today") LocalDate today);

    @Query("SELECT COALESCE(SUM(q.questionMarks), 0) FROM Question q WHERE q.examId = :examId")
    int sumQuestionMarks(@Param("examId") Long examId);
}
