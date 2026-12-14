package com.bxt.quickrent_management_be.dto.response;

public record ItemRatingsResponse(
        Long itemId,
        double averageRating,
        long totalRatings,
        PageResponse<RatingResponse> ratings
) {
}
