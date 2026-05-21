package com.questify.service;

import com.questify.dto.response.ApplicantListResponse;
import com.questify.entity.Exam;
import com.questify.entity.SuperUser;
import com.questify.enums.UserStatus;
import com.questify.repository.ExamRepository;
import com.questify.repository.SuperUserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminServiceImpl implements AdminService {

    private final SuperUserRepository superUserRepository;
    private final UserService userService;
    private final ExamRepository examRepository;

    @Override
    public Optional<SuperUser> findAdmin(String username) {
        return superUserRepository.findById(username);
    }

    @Override
    public List<ApplicantListResponse> getUsersByType(String usertype) {
        return userService.findByUsertype(usertype).stream()
                .map(u -> ApplicantListResponse.builder()
                        .id(u.getUserID())
                        .name(u.getUsername())
                        .email(u.getEmail())
                        .usertype(u.getUsertype().name())
                        .status(u.getStatus().name())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<Exam> getAllExams() {
        return examRepository.findAll();
    }

    @Override
    @Transactional
    public void updateUserStatus(Long userId, String status) {
        userService.updateStatus(userId, UserStatus.valueOf(status));
    }
}
