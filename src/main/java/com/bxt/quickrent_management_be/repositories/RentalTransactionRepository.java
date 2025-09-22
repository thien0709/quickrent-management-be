package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface RentalTransactionRepository extends JpaRepository<RentalTransaction, Long> {
    boolean existsByTransactionCode(String transactionCode);
    Optional<RentalTransaction> findByTransactionCode(String transactionCode);
    Optional<RentalTransaction> findByRentalRequest(RentalRequest rentalRequest);

    Long countByPaymentStatus(PaymentStatus status);


    @Query("SELECT SUM(rt.amount) FROM RentalTransaction rt WHERE rt.paymentStatus = 'PAID' AND rt.createdAt >= :startDate AND rt.createdAt <= :endDate")
    Double sumAmountByDateRange(@Param("startDate") Instant startDate, @Param("endDate") Instant endDate);

}
