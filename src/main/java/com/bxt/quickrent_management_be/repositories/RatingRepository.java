package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RatingRepository extends JpaRepository<Rating, Long> {

    @Override
    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    Optional<Rating> findById(Long id);

    @Override
    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    List<Rating> findAll();

    @Override
    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    Page<Rating> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    Rating findByTransactionId(Long transactionId);

    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    List<Rating> findByRatedUser(User user);

    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    Page<Rating> findByRatedUser(User user, Pageable pageable);

    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    List<Rating> findByItemId(Long itemId);

    @EntityGraph(attributePaths = {"rater", "ratedUser", "item"})
    Page<Rating> findByItemId(Long itemId, Pageable pageable);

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
