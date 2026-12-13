package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {
    Page<RentalRequest> findByRenter(User user, Pageable pageable);
    Page<RentalRequest> findByItemOwner(User user, Pageable pageable);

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
    );

    List<RentalRequest> findAllByRenter(User renter);

    Long countByStatus(RentalStatus status);
}
