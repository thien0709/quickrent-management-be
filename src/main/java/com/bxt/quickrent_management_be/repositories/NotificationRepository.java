package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.Notification;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Override
    @EntityGraph(attributePaths = {"user"})
    Optional<Notification> findById(Long id);

    @EntityGraph(attributePaths = {"user"})
    List<Notification> findByUser(User user);

    @EntityGraph(attributePaths = {"user"})
    Page<Notification> findByUser(User user, Pageable pageable);

    long countByUserIdAndIsReadFalse(Long userId);

    @Modifying
    @Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId AND n.isRead = false")
    int markAllAsReadByUserId(@Param("userId") Long userId);
}
