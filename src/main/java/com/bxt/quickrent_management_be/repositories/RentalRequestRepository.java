package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.RentalRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalRequestRepository extends JpaRepository<RentalRequest, Long> {
}
