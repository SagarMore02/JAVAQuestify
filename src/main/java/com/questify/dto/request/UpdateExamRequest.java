package com.questify.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateExamRequest {

    @NotNull
    private Long examId;

    @NotBlank
    private String name;

    @NotBlank
    private String appStartDate;

    @NotBlank
    private String appEndDate;

    @NotBlank
    private String examStartDate;

    @NotBlank
    private String examEndDate;

    @NotBlank
    private String examStartTime;

    @NotBlank
    private String examEndTime;

    @NotNull
    private Integer totalMarks;

    @NotNull
    private Integer passingMarks;

    @NotNull
    private Integer fees;

    @NotBlank
    private String syllabus;

    @NotBlank
    private String dept;
}
