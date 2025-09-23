package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface TransportPassengerRepository extends JpaRepository<TransportPassenger, Long> {
    Page<TransportPassenger> findByUser(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "user"})
    Page<TransportPassenger> findByUser_Id(Long userId, Pageable pageable);

    // Tôi là owner/driver → liệt kê tất cả passenger trên các chuyến do tôi lái
    @EntityGraph(attributePaths = {"transportService", "user"})
    @Query("""
           SELECT p
           FROM TransportPassenger p
           WHERE p.transportService.driver.id = :driverId
           """)
    Page<TransportPassenger> findByServiceDriverId(@Param("driverId") Long driverId, Pageable pageable);


    Long countByTransportServiceId(Long transportServiceId);
    List<TransportPassenger> findByTransportServiceId(Long transportServiceId);
    boolean existsByTransportServiceIdAndUserId(Long transportServiceId, Long userId);
}