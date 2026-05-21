package com.questify.repository;

import com.questify.entity.SuperUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SuperUserRepository extends JpaRepository<SuperUser, String> {
}
