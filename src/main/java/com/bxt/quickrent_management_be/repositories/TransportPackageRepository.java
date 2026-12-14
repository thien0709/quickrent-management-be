package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportPackage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TransportPackageRepository extends JpaRepository<TransportPackage, Long> {

    @Override
    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "sender", "receipt", "rentalRequest"})
    Optional<TransportPackage> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "sender", "receipt", "rentalRequest"})
    Page<TransportPackage> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "sender", "receipt", "rentalRequest"})
    Page<TransportPackage> findBySender_Id(Long senderId, Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "sender", "receipt", "rentalRequest"})
    Page<TransportPackage> findByReceipt_Id(Long receiptId, Pageable pageable);

    Long countByTransportServiceId(Long transportServiceId);

    @EntityGraph(attributePaths = {"transportService", "transportService.driver", "sender", "receipt", "rentalRequest"})
    List<TransportPackage> findByTransportServiceId(Long transportServiceId);
}
