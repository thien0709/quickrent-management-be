package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransportPackageRepository extends JpaRepository<TransportPackage, Long> {
    Page<TransportPackage> findBySender(User sender, Pageable pageable);
    Page<TransportPackage> findByReceipt(User receipt, Pageable pageable);
}
