package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;

import java.util.List;

public interface RatingService {
    RatingResponse createRating(RatingRequest rating);
    Rating updateRating(Long ratingId, RatingRequest request);
    Rating getRatingById(Long rating);
    void deleteRating(Long ratingId);
    List<Rating> getRatingsByUserId(Long userId);
    double calculateAverageRating(Long userId);
    double calculateAverageRatingByItemId(Long itemId);
    List<Rating> getAllRatings();
}
