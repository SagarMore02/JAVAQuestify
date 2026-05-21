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
public class OrgStatusRequest {

    // PersonalID
    @NotNull
    private Long id;

    @NotBlank
    private String status;

    // PersonalID — kept for Node.js compatibility (same value as id)
    @NotNull
    private Long ename;
}
