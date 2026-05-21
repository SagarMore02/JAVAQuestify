package com.questify.entity;

import com.questify.enums.Department;
import com.questify.enums.ExamStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "exam_master")
public class Exam {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "examID")
    private Long examID;

    @Column(name = "organizerID")
    private Long organizerID;

    @Convert(converter = DepartmentConverter.class)
    @Column(name = "Department")
    private Department department;

    @Column(name = "name")
    private String name;

    @Column(name = "app_start_date")
    private LocalDate appStartDate;

    @Column(name = "app_end_date")
    private LocalDate appEndDate;

    @Column(name = "exam_start_time")
    private LocalTime examStartTime;

    @Column(name = "exam_start_date")
    private LocalDate examStartDate;

    @Column(name = "exam_end_date")
    private LocalDate examEndDate;

    @Column(name = "exam_end_time")
    private LocalTime examEndTime;

    @Column(name = "total_marks")
    private Integer totalMarks;

    @Column(name = "passing_marks")
    private Integer passingMarks;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private ExamStatus status;

    @Column(name = "fees")
    private Integer fees;

    @Column(name = "syllabus")
    private String syllabus;

    @Column(name = "timestamp", insertable = false, updatable = false)
    private LocalDateTime timestamp;
}
