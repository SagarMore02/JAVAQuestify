package com.questify.service;

import com.questify.dto.response.ApplicantListResponse;
import com.questify.entity.Exam;
import com.questify.entity.SuperUser;

import java.util.List;
import java.util.Optional;

public interface AdminService {
    Optional<SuperUser> findAdmin(String username);
    List<ApplicantListResponse> getUsersByType(String usertype);
    List<Exam> getAllExams();
    void updateUserStatus(Long userId, String status);
}
