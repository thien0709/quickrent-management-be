package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.TransactionImageType;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransactionImageRepository extends JpaRepository<TransactionsImage, Long> {

    @EntityGraph(attributePaths = {"transaction"})
    List<TransactionsImage> findByTransaction(RentalTransaction rentalTransaction);

    long countByTransactionAndImageType(RentalTransaction rentalTransaction, TransactionImageType imageType);
}
