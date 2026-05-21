package com.questify.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExamResponse {

    private Long examID;
    private Long organizerID;
    private String name;
    private String appStartDate;
    private String appEndDate;
    private String examStartDate;
    private String examEndDate;
    private String examStartTime;
    private String examEndTime;
    private Integer totalMarks;
    private Integer passingMarks;
    private String status;
    private Integer fees;
    private String syllabus;
    private String department;
    private String timestamp;
}
