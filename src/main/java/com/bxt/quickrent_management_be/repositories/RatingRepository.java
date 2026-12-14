package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Rating findByTransactionId(Long transactionId);

    List<Rating> findByRatedUser(User user);

    List<Rating> findByItemId(Long itemId);

    boolean existsByTransactionTypeAndTransactionIdAndRaterId(
            TransactionType transactionType,
            Long transactionId,
            Long raterId
    );

    @Query("SELECT COALESCE(AVG(r.ratingScore), 0.0) FROM Rating r WHERE r.ratedUser.id = :userId")
    double calculateAverageScoreByRatedUserId(@Param("userId") Long userId);

    @Query("SELECT COALESCE(AVG(r.ratingScore), 0.0) FROM Rating r WHERE r.item.id = :itemId")
    double calculateAverageScoreByItemId(@Param("itemId") Long itemId);
}
