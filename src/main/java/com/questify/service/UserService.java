package com.questify.service;

import com.questify.entity.User;
import com.questify.enums.UserStatus;

import java.util.List;
import java.util.Optional;

public interface UserService {
    User findById(Long id);
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    List<User> findByUsertype(String usertype);
    void updatePassword(String username, String hashedPassword);
    void updateStatus(Long id, UserStatus status);
    void updateActiveTokenJti(Long id, String jti);
    User save(User user);
}
