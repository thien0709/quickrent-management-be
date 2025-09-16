package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportPassengerRepository extends JpaRepository<TransportPassenger, Long> {
    Page<TransportPassenger> findByUser(User user, Pageable pageable);
}
