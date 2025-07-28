package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
}
