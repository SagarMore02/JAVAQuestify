package com.questify.controller;

import com.questify.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class UserController {

    @GetMapping("/profile")
    public ResponseEntity<Map<String, Object>> getProfile(Authentication auth) {
        User user = (User) auth.getPrincipal();
        return ResponseEntity.ok(Map.of(
                "username", user.getUsername(),
                "firstname", user.getFirstname() != null ? user.getFirstname() : "",
                "lastname", user.getLastname() != null ? user.getLastname() : "",
                "mobile", user.getMobile() != null ? user.getMobile() : "",
                "email", user.getEmail() != null ? user.getEmail() : ""
        ));
    }
}
