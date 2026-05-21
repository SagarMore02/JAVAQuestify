package com.questify.dto.request;

import jakarta.validation.constraints.Min;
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
public class AddExamRequest {

    @NotBlank
    private String examTitle;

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
    @Min(1)
    private Integer totalMarks;

    @NotNull
    @Min(1)
    private Integer passingMarks;

    @NotNull
    @Min(0)
    private Integer fees;

    @NotBlank
    private String syllabus;

    @NotBlank
    private String dept;
}
