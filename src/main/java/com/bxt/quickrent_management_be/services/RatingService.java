package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;

import java.util.List;

public interface RatingService {
    Rating createRating(RatingRequest rating);
    Rating updateRating(Long ratingId, RatingRequest request);
    Rating getRatingById(Long rating);
    void deleteRating(Long ratingId);
    List<Rating> getRatingsByTransportServiceId(Long transportServiceId);
    List<Rating> getRatingsByUserId(Long userId);
    double calculateAverageRating(Long transportServiceId);
    List<Rating> getAllRatings();
    List<Rating> getRatingsByUserIdAndTransportServiceId(Long userId, Long transportServiceId);

}
