package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RatingRepository extends JpaRepository<Rating, Long> {
    Rating findByTransactionId(Long transactionId);

    List<Rating> findByRatedUser(User user);
}
