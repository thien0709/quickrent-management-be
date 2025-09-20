package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportPackageRepository extends JpaRepository<TransportPackage, Long> {
    @EntityGraph(attributePaths = {"transportService", "sender", "receipt"})
    Page<TransportPackage> findBySender_Id(Long senderId, Pageable pageable);

    @EntityGraph(attributePaths = {"transportService", "sender", "receipt"})
    Page<TransportPackage> findByReceipt_Id(Long receiptId, Pageable pageable);
}
