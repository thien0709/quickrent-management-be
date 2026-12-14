package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface TransportServiceRepository extends JpaRepository<TransportService, Long> {

    @Override
    @EntityGraph(attributePaths = {"driver"})
    Optional<TransportService> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"driver"})
    List<TransportService> findAll();

    @Override
    @EntityGraph(attributePaths = {"driver"})
    Page<TransportService> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"driver"})
    Page<TransportService> findByDriver(User driver, Pageable pageable);

    @Query("SELECT DISTINCT ts FROM TransportService ts " +
            "LEFT JOIN TransportPassenger tp ON ts.id = tp.transportService.id " +
            "LEFT JOIN TransportPackage tpack ON ts.id = tpack.transportService.id " +
            "WHERE tp.user = :user OR tpack.sender = :user OR tpack.receipt = :user")
    Page<TransportService> findServicesByParticipant(@Param("user") User user, Pageable pageable);

    Long countByStatus(TransportStatus status);

    @Query("SELECT SUM(ts.deliveryFee) FROM TransportService ts WHERE ts.status = 'COMPLETED' AND ts.createdAt >= :startDate AND ts.createdAt <= :endDate")
    Double sumDeliveryFeeByDateRange(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    @Query("SELECT FUNCTION('YEAR', ts.createdAt), FUNCTION('MONTH', ts.createdAt), SUM(ts.deliveryFee) " +
            "FROM TransportService ts " +
            "WHERE ts.status = 'COMPLETED' AND ts.createdAt >= :startDate AND ts.createdAt <= :endDate " +
            "GROUP BY FUNCTION('YEAR', ts.createdAt), FUNCTION('MONTH', ts.createdAt)")
    List<Object[]> sumMonthlyCompletedDeliveryFee(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

    List<TransportService> findByDriverId(Long driverId);
}
