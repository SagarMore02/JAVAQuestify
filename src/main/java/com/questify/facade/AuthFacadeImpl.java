package com.questify.facade;

import com.questify.dto.request.*;
import com.questify.dto.response.LoginResponse;
import com.questify.dto.response.MessageResponse;
import com.questify.entity.*;
import com.questify.enums.Department;
import com.questify.enums.UserStatus;
import com.questify.enums.UserType;
import com.questify.exception.BadRequestException;
import com.questify.exception.ConflictException;
import com.questify.exception.ResourceNotFoundException;
import com.questify.exception.UnauthorizedException;
import com.questify.repository.OrganizationRepository;
import com.questify.repository.OrganizerOrganizationRepository;
import com.questify.security.JwtUtil;
import com.questify.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class AuthFacadeImpl implements AuthFacade {

    private final UserService userService;
    private final OtpService otpService;
    private final EmailService emailService;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;
    private final OrganizationRepository organizationRepository;
    private final OrganizerOrganizationRepository organizerOrgRepository;

    @Override
    @Transactional
    public MessageResponse register(RegisterRequest request) {
        if (!request.getPass().equals(request.getConfirmPassword())) {
            throw new BadRequestException("Passwords do not match.");
        }

        String username = request.getUsername().toLowerCase();
        if (userService.existsByUsername(username)) {
            throw new ConflictException("Username already exists");
        }

        // Check org exists and is active if Organizer with valid organId
        String organId = request.getOrganId();
        if ("Organizer".equals(request.getUsertype()) && organId != null && !"-1".equals(organId)) {
            User org = userService.findById(Long.parseLong(organId));
            if (org.getStatus() != UserStatus.Active) {
                throw new BadRequestException("Organization not Active.");
            }
        }

        // Lowercase username before storing
        request.setUsername(username);
        String hashedPassword = passwordEncoder.encode(request.getPass());
        String otp = otpService.generateAndStorePendingRegistration(request, hashedPassword);
        emailService.sendOtpEmail(request.getEmail(), otp);

        return new MessageResponse("OTP sent to your email.");
    }

    @Override
    @Transactional
    public MessageResponse verifyOtp(VerifyOtpRequest request) {
        PendingRegistration pending = otpService.findPendingRegistration(request.getUsername())
                .orElseThrow(() -> new BadRequestException("OTP not found. Please request again."));

        if (!pending.getOtpCode().equals(request.getOtp())) {
            throw new BadRequestException("Invalid OTP.");
        }

        if (LocalDateTime.now().isAfter(pending.getExpiresAt())) {
            otpService.deletePendingRegistration(request.getUsername());
            throw new BadRequestException("OTP expired. Please request again.");
        }

        User user = new User();
        user.setUsername(pending.getUsername());
        user.setPassword(pending.getHashedPassword());
        user.setFirstname(pending.getFname());
        user.setLastname(pending.getLname());
        user.setUsertype(pending.getUsertype());
        user.setMobile(pending.getMobile());
        user.setEmail(pending.getEmail());
        user.setStatus(UserStatus.Pending);

        if (pending.getUsertype() == UserType.Applicant) {
            user.setDepartment(pending.getDepartment() != null ? pending.getDepartment() : Department.NA);
        }

        User savedUser = userService.save(user);

        if (pending.getUsertype() == UserType.Organization) {
            Organization org = new Organization();
            org.setOrganizationID(savedUser.getUserID());
            org.setName(pending.getFname());
            org.setLocation(pending.getLocation());
            organizationRepository.save(org);
        }

        if (pending.getUsertype() == UserType.Organizer && pending.getOrganId() != null && pending.getOrganId() != -1) {
            OrganizerOrganization oo = new OrganizerOrganization();
            oo.setId(new OrganizerOrganizationId(savedUser.getUserID(), (long) pending.getOrganId()));
            organizerOrgRepository.save(oo);
        }

        otpService.deletePendingRegistration(request.getUsername());
        return new MessageResponse("Registration successful!");
    }

    @Override
    @Transactional
    public LoginResponse login(LoginRequest request) {
        User user = userService.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("No such username found."));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Incorrect password.");
        }

        if (user.getStatus() == UserStatus.Inactive) {
            throw new UnauthorizedException("Inactive User.");
        }
        if (user.getStatus() == UserStatus.Pending) {
            throw new UnauthorizedException("User not verified by admin.");
        }

        // Concurrent session prevention via JTI
        if (user.getActiveTokenJti() != null) {
            throw new BadRequestException("User already logged in from another session.");
        }

        JwtUtil.JwtToken jwtToken = jwtUtil.generateToken(user);
        userService.updateActiveTokenJti(user.getUserID(), jwtToken.jti());

        String redirectURL = switch (user.getUsertype()) {
            case Applicant -> "/applicantDash";
            case Organizer -> "/organ";
            case Organization -> "/OrganizationFrame.html";
        };

        return LoginResponse.builder()
                .token(jwtToken.token())
                .username(user.getUsername())
                .redirectURL(redirectURL)
                .build();
    }

    @Override
    @Transactional
    public MessageResponse forgotPassword(ForgotPasswordRequest request) {
        // email field in request maps to username
        User user = userService.findByUsername(request.getEmail())
                .orElseThrow(() -> new BadRequestException("User not found"));

        String token = otpService.generateAndStoreResetToken(user.getUsername());
        emailService.sendResetTokenEmail(user.getEmail(), token);

        return new MessageResponse("Token has been sent to your email");
    }

    @Override
    @Transactional
    public MessageResponse resetPassword(ResetPasswordRequest request) {
        User user = userService.findByUsername(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found."));

        if (!otpService.validateResetToken(user.getUsername(), request.getToken())) {
            throw new BadRequestException("Invalid or expired token");
        }

        String hashedPassword = passwordEncoder.encode(request.getNewPassword());
        userService.updatePassword(user.getUsername(), hashedPassword);
        otpService.deleteResetToken(user.getUsername());

        return new MessageResponse("Password updated successfully");
    }

    @Override
    @Transactional
    public MessageResponse logout(Long userId) {
        userService.updateActiveTokenJti(userId, null);
        return new MessageResponse("Logged out successfully.");
    }
}
