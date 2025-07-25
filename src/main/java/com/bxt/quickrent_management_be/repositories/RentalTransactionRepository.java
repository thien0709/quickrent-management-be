package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.RentalTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RentalTransactionRepository extends JpaRepository<RentalTransaction, Long> {
    boolean existsByTransactionCode(String transactionCode);
}
