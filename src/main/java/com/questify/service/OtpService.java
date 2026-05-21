package com.questify.service;

import com.questify.dto.request.RegisterRequest;
import com.questify.entity.PendingRegistration;

import java.util.Optional;

public interface OtpService {
    String generateAndStorePendingRegistration(RegisterRequest request, String hashedPassword);
    Optional<PendingRegistration> findPendingRegistration(String username);
    void deletePendingRegistration(String username);
    String generateAndStoreResetToken(String username);
    boolean validateResetToken(String username, String token);
    void deleteResetToken(String username);
}
