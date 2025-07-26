package com.bxt.quickrent_management_be.repositories;

import aj.org.objectweb.asm.commons.Remapper;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RentalTransactionRepository extends JpaRepository<RentalTransaction, Long> {
    boolean existsByTransactionCode(String transactionCode);
    Optional<RentalTransaction> findByTransactionCode(String transactionCode);

}
