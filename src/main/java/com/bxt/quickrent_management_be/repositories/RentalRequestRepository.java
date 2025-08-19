package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.User;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {
    List<RentalRequest> findByRenter(User user);
    List<RentalRequest> findByItemOwner(User user);

    @Query("SELECT r FROM RentalRequest r WHERE r.item.id = :itemId " +
            "AND r.id <> :confirmedRequestId " +
            "AND r.status = 'PENDING' " +
            "AND r.rentalStartTime < :confirmedEndTime " +
            "AND :confirmedStartTime < r.rentalEndTime")
    List<RentalRequest> findConflictingRequests(
            @Param("itemId") Long itemId,
            @Param("confirmedRequestId") Long confirmedRequestId,
            @Param("confirmedStartTime") Instant confirmedStartTime,
            @Param("confirmedEndTime") Instant confirmedEndTime
    );}
