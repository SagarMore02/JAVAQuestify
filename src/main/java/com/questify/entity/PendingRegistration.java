package com.questify.entity;

import com.questify.enums.Department;
import com.questify.enums.UserType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pending_registrations")
public class PendingRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "otp_code", length = 6)
    private String otpCode;

    @Column(name = "hashed_password", length = 300)
    private String hashedPassword;

    @Column(name = "fname", length = 10)
    private String fname;

    @Column(name = "lname", length = 10)
    private String lname;

    @Column(name = "email", length = 50)
    private String email;

    @Column(name = "mobile", length = 15)
    private String mobile;

    @Enumerated(EnumType.STRING)
    @Column(name = "usertype")
    private UserType usertype;

    @Column(name = "organ_id", columnDefinition = "INT DEFAULT -1")
    private Integer organId;

    @Column(name = "location", length = 15, columnDefinition = "VARCHAR(15) DEFAULT 'Pune'")
    private String location;

    @Convert(converter = DepartmentConverter.class)
    @Column(name = "department")
    private Department department;

    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
}
