package com.questify.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UpdatePassingMarksRequest {

    @NotNull
    private Long examId;

    @NotNull
    @Min(1)
    private Integer passingMarks;
}
