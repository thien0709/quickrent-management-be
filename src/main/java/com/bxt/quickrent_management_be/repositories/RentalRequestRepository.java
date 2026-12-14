package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {

    @Override
    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    Optional<RentalRequest> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    Page<RentalRequest> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    Page<RentalRequest> findByRenter(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    Page<RentalRequest> findByItemOwner(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    List<RentalRequest> findByRenterIdAndStatus(Long renterId, RentalStatus status);

    @Query("SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END FROM RentalRequest r " +
            "WHERE r.item.id = :itemId " +
            "AND (:excludeRequestId IS NULL OR r.id <> :excludeRequestId) " +
            "AND r.status IN :activeStatuses " +
            "AND r.rentalStartTime < :endTime " +
            "AND :startTime < r.rentalEndTime")
    boolean existsOverlappingRequest(
            @Param("itemId") Long itemId,
            @Param("excludeRequestId") Long excludeRequestId,
            @Param("activeStatuses") Collection<RentalStatus> activeStatuses,
            @Param("startTime") Instant startTime,
            @Param("endTime") Instant endTime
    );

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

    @EntityGraph(attributePaths = {"item", "item.owner", "renter"})
    List<RentalRequest> findAllByRenter(User renter);

    Long countByStatus(RentalStatus status);
}
