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
import java.util.Optional;

public interface TransportPassengerRepository extends JpaRepository<TransportPassenger, Long> {

    @Override
    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "user"})
    Optional<TransportPassenger> findById(Long id);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "user"})
    Page<TransportPassenger> findByUser(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "user"})
    Page<TransportPassenger> findByUser_Id(Long userId, Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "user"})
    @Query("""
           SELECT p
           FROM TransportPassenger p
           WHERE p.transportService.driver.id = :driverId
           """)
    Page<TransportPassenger> findByServiceDriverId(@Param("driverId") Long driverId, Pageable pageable);

    Long countByTransportServiceId(Long transportServiceId);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "user"})
    List<TransportPassenger> findByTransportServiceId(Long transportServiceId);

    boolean existsByTransportServiceIdAndUserId(Long transportServiceId, Long userId);
}
