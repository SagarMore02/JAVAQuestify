package com.questify.controller;

import com.questify.dto.request.*;
import com.questify.dto.response.LoginResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.User;
import com.questify.facade.AuthFacade;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class AuthController {

    private final AuthFacade authFacade;

    @PostMapping("/register")
    public ResponseEntity<MessageResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authFacade.register(request));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<MessageResponse> verifyOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return ResponseEntity.ok(authFacade.verifyOtp(request));
    }

    @PostMapping("/login-packet")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authFacade.login(request));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        return ResponseEntity.ok(authFacade.forgotPassword(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        return ResponseEntity.ok(authFacade.resetPassword(request));
    }

    @GetMapping("/logout")
    public ResponseEntity<MessageResponse> logout(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(authFacade.logout(user.getUserID()));
    }
}
