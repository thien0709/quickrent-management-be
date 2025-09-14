package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TransportServiceRepository extends JpaRepository<TransportService, Long> {Page<TransportService> findByDriver(User driver, Pageable pageable);
    @Query("SELECT DISTINCT ts FROM TransportService ts " +
            "LEFT JOIN TransportPassenger tp ON ts.id = tp.transportService.id " +
            "LEFT JOIN TransportPackage tpack ON ts.id = tpack.transportService.id " +
            "WHERE tp.user = :user OR tpack.sender = :user OR tpack.receipt = :user")
    Page<TransportService> findServicesByParticipant(@Param("user") User user, Pageable pageable);
}
