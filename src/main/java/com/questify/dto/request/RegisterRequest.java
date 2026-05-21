package com.questify.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank
    private String fname;

    private String lname;

    @Email
    @NotBlank
    private String email;

    @NotBlank
    private String mobileno;

    @NotBlank
    private String username;

    @NotBlank
    @Size(min = 6)
    private String pass;

    @NotBlank
    private String confirmPassword;

    @NotBlank
    private String usertype;

    @Builder.Default
    private String organId = "-1";

    private String location;

    private String dept;
}
