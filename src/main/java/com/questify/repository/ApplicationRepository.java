package com.questify.repository;

import com.questify.entity.Application;
import com.questify.enums.AppStatus;
import com.questify.enums.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    Optional<Application> findByExamIdAndApplicationId(Long examId, Long applicationId);
    boolean existsByExamIdAndApplicationId(Long examId, Long applicationId);

    List<Application> findByApplicationId(Long applicationId);

    @Query("SELECT a FROM Application a WHERE a.applicationId = :userId AND a.attendance != 'Pending'")
    List<Application> findByApplicationIdNotPending(@Param("userId") Long userId);

    @Query("SELECT a FROM Application a JOIN Exam e ON a.examId = e.examID WHERE a.applicationId = :userId AND a.attendance = 'Pending'")
    List<Application> findPendingByApplicationId(@Param("userId") Long userId);

    @Query("SELECT a FROM Application a WHERE a.examId IN (SELECT e.examID FROM Exam e WHERE e.organizerId = :organizerId)")
    List<Application> findByOrganizerExams(@Param("organizerId") Long organizerId);

    @Modifying
    @Query("UPDATE Application a SET a.appstatus = :status WHERE a.personalID = :personalId")
    int updateAppStatus(@Param("personalId") Long personalId, @Param("status") AppStatus status);

    @Modifying
    @Query("UPDATE Application a SET a.attendance = :attendance WHERE a.examId = :examId AND a.applicationId = :userId")
    int updateAttendance(@Param("examId") Long examId, @Param("userId") Long userId, @Param("attendance") AttendanceStatus attendance);

    @Query("SELECT e FROM Exam e WHERE e.examID IN (SELECT a.examId FROM Application a WHERE a.applicationId = :userId)")
    List<com.questify.entity.Exam> findAppliedExams(@Param("userId") Long userId);

    @Query(value = """
            SELECT app.PersonalID, app.applicationID, u.firstname, u.lastname,
                   e.name, app.adhaarcard, app.feesstatus, app.appstatus, app.attendance
            FROM application_master app
            JOIN exam_master e ON app.examID = e.examID
            JOIN user_master u ON app.applicationID = u.userID
            """, nativeQuery = true)
    List<Object[]> findAllApplicantsWithDetails();
}
