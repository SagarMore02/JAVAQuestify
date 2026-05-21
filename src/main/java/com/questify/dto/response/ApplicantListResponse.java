package com.questify.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicantListResponse {

    private Long id;
    private String name;
    private String email;
    private String usertype;
    private String status;
}
