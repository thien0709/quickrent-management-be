package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserFcmTokenRepository extends JpaRepository<UserFcmToken, Long> {
    List<UserFcmToken> findByUser(User user);
    Optional<UserFcmToken> findByUserAndFcmToken(User user, String token);
    void deleteByFcmToken(String token);
    List<UserFcmToken> findAllByUserId(Long userId);

    void deleteAllByUser(User user);
    Optional<UserFcmToken> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
}
