package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class RatingServiceImpl implements RatingService {
    @Autowired
    private RatingRepository ratingRepository;
    @Autowired
    private RatingMapper ratingMapper;

    @Autowired
    private RentalTransactionRepository rentalTransactionRepository;
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Autowired
    private UserRepository userRepository;

    @Override
    public Rating createRating(RatingRequest request) {

        Rating rating = ratingMapper.toEntity(request);
        User rater = userRepository.findById(request.getRaterId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getRaterId()));
        User ratedUser = userRepository.findById(request.getRatedUserId()).orElseThrow(() -> new RuntimeException("User not found with id: " + request.getRatedUserId()));
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setCreatedAt(Instant.now());

        return ratingRepository.save(rating);
    }

    @Override
    public Rating updateRating(Long ratingId, RatingRequest request) {
        Rating existingRating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Rating not found with id: " + ratingId));

        if (request.getReviewComment() != null) {
            existingRating.setReviewComment(request.getReviewComment());
        }
        if (request.getRatingScore() != null) {
            existingRating.setRatingScore(request.getRatingScore());
        }
        existingRating.setCreatedAt(Instant.now());
        return ratingRepository.save(existingRating);
    }

    @Override
    public Rating getRatingById(Long rating) {
        return ratingRepository.findById(rating)
                .orElseThrow(() -> new RuntimeException("Rating not found with id: " + rating));
    }

    @Override
    public void deleteRating(Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new RuntimeException("Rating not found with id: " + ratingId));
        ratingRepository.delete(rating);
    }

    @Override
    public List<Rating> getRatingsByTransportServiceId(Long transportServiceId) {
        TransportService transportService = transportServiceRepository.findById(transportServiceId)
                .orElseThrow(() -> new RuntimeException("Transport service not found with id: " + transportServiceId));
        return ratingRepository.findByTransportService(transportService);
    }

    @Override
    public List<Rating> getRatingsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        return ratingRepository.findByRatedUser(user);
    }

    @Override
    public double calculateAverageRating(Long transportServiceId) {
        List<Rating> ratings = getRatingsByTransportServiceId(transportServiceId);
        if (ratings.isEmpty()) {
            return 0.0;
        }
        double totalScore = ratings.stream().mapToDouble(Rating::getRatingScore).sum();
        return totalScore / ratings.size();
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    @Override
    public List<Rating> getRatingsByUserIdAndTransportServiceId(Long userId, Long transportServiceId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));
        TransportService transportService = transportServiceRepository.findById(transportServiceId)
                .orElseThrow(() -> new RuntimeException("Transport service not found with id: " + transportServiceId));
        return ratingRepository.findByRatedUserAndTransportService(user, transportService);
    }
}
