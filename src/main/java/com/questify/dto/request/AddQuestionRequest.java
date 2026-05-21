package com.questify.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddQuestionRequest {

    @NotNull
    private Long examId;

    @NotBlank
    private String question;

    @NotNull
    @Min(1)
    private Integer questionMarks;

    @NotNull
    @Size(min = 2, max = 6)
    private List<String> options;

    @NotBlank
    private String correctOpt;
}
