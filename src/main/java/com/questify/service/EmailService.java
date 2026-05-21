package com.questify.service;

public interface EmailService {
    void sendOtpEmail(String toEmail, String otp);
    void sendResetTokenEmail(String toEmail, String token);
}
