package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.security.JwtPrincipal;

import java.util.List;

public interface RatingService {
    RatingResponse createRating(RatingRequest rating);
    RatingResponse createRating(RatingRequest rating, JwtPrincipal principal);
    Rating updateRating(Long ratingId, RatingRequest request);
    Rating updateRating(Long ratingId, RatingRequest request, JwtPrincipal principal);
    Rating getRatingById(Long rating);
    void deleteRating(Long ratingId);
    void deleteRating(Long ratingId, JwtPrincipal principal);
    List<Rating> getRatingsByUserId(Long userId);
    double calculateAverageRating(Long userId);
    double calculateAverageRatingByItemId(Long itemId);
    List<Rating> getAllRatings();
}
