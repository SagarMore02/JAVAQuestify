package com.questify.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "superuser")
public class SuperUser {

    @Id
    @Column(name = "username", length = 20)
    private String username;

    @Column(name = "password", length = 300)
    private String password;
}
