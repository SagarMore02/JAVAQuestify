package com.questify.service;

import com.questify.entity.User;
import com.questify.enums.UserStatus;
import com.questify.enums.UserType;
import com.questify.exception.ResourceNotFoundException;
import com.questify.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }

    @Override
    public List<User> findByUsertype(String usertype) {
        return userRepository.findByUsertype(UserType.valueOf(usertype));
    }

    @Override
    @Transactional
    public void updatePassword(String username, String hashedPassword) {
        userRepository.updatePassword(username, hashedPassword);
    }

    @Override
    @Transactional
    public void updateStatus(Long id, UserStatus status) {
        userRepository.updateStatus(id, status);
    }

    @Override
    @Transactional
    public void updateActiveTokenJti(Long id, String jti) {
        userRepository.updateActiveTokenJti(id, jti);
    }

    @Override
    @Transactional
    public User save(User user) {
        return userRepository.save(user);
    }
}
