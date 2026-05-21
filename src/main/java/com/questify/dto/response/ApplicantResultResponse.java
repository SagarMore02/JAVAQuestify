package com.questify.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicantResultResponse {

    private Long personalID;
    private Long applicationID;
    private String applicantName;
    private String applicantLastname;
    private Long examID;
    private String examName;
    private Integer marksObtained;
    private Integer totalMarks;
    private Integer passingMarks;
    // "Passed" or "Failed"
    private String status;
}
