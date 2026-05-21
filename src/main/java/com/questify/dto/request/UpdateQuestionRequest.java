package com.questify.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdateQuestionRequest {

    @NotNull
    private Long questionId;

    @NotNull
    private Long examId;

    @NotBlank
    private String updatedQuestion;

    private List<String> options;

    @NotBlank
    private String correctOption;

    @NotNull
    private Integer totalMarks;
}
