package com.questify.repository;

import com.questify.entity.User;
import com.questify.enums.UserStatus;
import com.questify.enums.UserType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findByUsertype(UserType usertype);

    @Modifying
    @Query("UPDATE User u SET u.password = :password WHERE u.username = :username")
    int updatePassword(@Param("username") String username, @Param("password") String password);

    @Modifying
    @Query("UPDATE User u SET u.status = :status WHERE u.userID = :id")
    int updateStatus(@Param("id") Long id, @Param("status") UserStatus status);

    @Modifying
    @Query("UPDATE User u SET u.activeTokenJti = :jti WHERE u.userID = :id")
    int updateActiveTokenJti(@Param("id") Long id, @Param("jti") String jti);
}
