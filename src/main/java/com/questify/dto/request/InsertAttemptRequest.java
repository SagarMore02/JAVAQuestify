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
public class InsertAttemptRequest {

    @NotNull
    private Long examId;

    @NotNull
    private Long questionId;

    @NotBlank
    private String selAnswer;
}
