package com.questify.facade;

import com.questify.dto.request.*;
import com.questify.dto.response.LoginResponse;
import com.questify.dto.response.MessageResponse;

public interface AuthFacade {
    MessageResponse register(RegisterRequest request);
    MessageResponse verifyOtp(VerifyOtpRequest request);
    LoginResponse login(LoginRequest request);
    MessageResponse forgotPassword(ForgotPasswordRequest request);
    MessageResponse resetPassword(ResetPasswordRequest request);
    MessageResponse logout(Long userId);
}
