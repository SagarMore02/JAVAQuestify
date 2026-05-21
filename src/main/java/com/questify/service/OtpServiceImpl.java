package com.questify.service;

import com.questify.dto.request.RegisterRequest;
import com.questify.entity.PendingRegistration;
import com.questify.enums.Department;
import com.questify.enums.UserType;
import com.questify.repository.PendingRegistrationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
public class OtpServiceImpl implements OtpService {

    private final PendingRegistrationRepository pendingRepo;
    private final Map<String, ResetTokenEntry> resetTokens = new ConcurrentHashMap<>();
    private final Random random = new Random();

    @Override
    @Transactional
    public String generateAndStorePendingRegistration(RegisterRequest req, String hashedPassword) {
        pendingRepo.deleteByUsername(req.getUsername());

        String otp = String.format("%06d", random.nextInt(1_000_000));

        PendingRegistration pending = new PendingRegistration();
        pending.setUsername(req.getUsername());
        pending.setOtpCode(otp);
        pending.setHashedPassword(hashedPassword);
        pending.setFname(req.getFname());
        pending.setLname(req.getLname());
        pending.setEmail(req.getEmail());
        pending.setMobile(req.getMobileno());
        pending.setUsertype(UserType.valueOf(req.getUsertype()));
        pending.setOrganId(req.getOrganId() != null ? Integer.parseInt(req.getOrganId()) : -1);
        pending.setLocation(req.getLocation() != null ? req.getLocation() : "Pune");

        if (req.getDept() != null && !req.getDept().isEmpty()) {
            try {
                pending.setDepartment(Department.fromValue(req.getDept()));
            } catch (IllegalArgumentException e) {
                pending.setDepartment(Department.NA);
            }
        } else {
            pending.setDepartment(Department.NA);
        }

        pending.setExpiresAt(LocalDateTime.now().plusMinutes(5));
        pendingRepo.save(pending);
        return otp;
    }

    @Override
    public Optional<PendingRegistration> findPendingRegistration(String username) {
        return pendingRepo.findByUsername(username);
    }

    @Override
    @Transactional
    public void deletePendingRegistration(String username) {
        pendingRepo.deleteByUsername(username);
    }

    @Override
    public String generateAndStoreResetToken(String username) {
        String token = String.format("%06d", random.nextInt(1_000_000));
        resetTokens.put(username, new ResetTokenEntry(token, LocalDateTime.now().plusHours(1)));
        return token;
    }

    @Override
    public boolean validateResetToken(String username, String token) {
        ResetTokenEntry entry = resetTokens.get(username);
        return entry != null && entry.token.equals(token) && LocalDateTime.now().isBefore(entry.expiresAt);
    }

    @Override
    public void deleteResetToken(String username) {
        resetTokens.remove(username);
    }

    private static class ResetTokenEntry {
        final String token;
        final LocalDateTime expiresAt;

        ResetTokenEntry(String token, LocalDateTime expiresAt) {
            this.token = token;
            this.expiresAt = expiresAt;
        }
    }
}
