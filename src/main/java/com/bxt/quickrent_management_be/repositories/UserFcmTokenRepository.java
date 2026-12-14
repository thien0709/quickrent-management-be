package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.entities.UserFcmToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserFcmTokenRepository extends JpaRepository<UserFcmToken, Long> {
    List<UserFcmToken> findByUser(User user);
    Optional<UserFcmToken> findByUserAndFcmToken(User user, String token);
    void deleteByFcmToken(String token);

    @Modifying
    @Query("DELETE FROM UserFcmToken t WHERE t.user.id = :userId AND t.fcmToken IN :tokens")
    void deleteByUserIdAndFcmTokenIn(@Param("userId") Long userId, @Param("tokens") Collection<String> tokens);

    List<UserFcmToken> findAllByUserId(Long userId);

    void deleteAllByUser(User user);
    Optional<UserFcmToken> findFirstByUserIdOrderByCreatedAtDesc(Long userId);
}
