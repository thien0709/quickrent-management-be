package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiRatingController {

    private final RatingService ratingService;

    @PostMapping("/ratings")
    public ResponseEntity<RatingResponse> createRating(
            @ModelAttribute RatingRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RatingResponse rating = ratingService.createRating(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }

    @PatchMapping("/ratings/{id}")
    public ResponseEntity<Map<String, String>> updateRating(
            @PathVariable Long id,
            @ModelAttribute RatingRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        ratingService.updateRating(id, request, principal);
        return ResponseEntity.ok(Map.of("message", "Rating updated successfully"));
    }

    @DeleteMapping("/ratings/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteRating(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        ratingService.deleteRating(id, principal);
        return ResponseEntity.ok(Map.of("message", "Rating deleted successfully"));
    }

    @GetMapping("/ratings/get/{id}")
    public ResponseEntity<Rating> getRatingById(@PathVariable Long id) {
        return ResponseEntity.ok(ratingService.getRatingById(id));
    }

    @GetMapping("/ratings/user/{userId}")
    public ResponseEntity<List<Rating>> getRatingsByUserId(@PathVariable Long userId) {
        return ResponseEntity.ok(ratingService.getRatingsByUserId(userId));
    }

    @GetMapping("/ratings/average/{userId}")
    public ResponseEntity<Double> calculateAverageRating(@PathVariable Long userId) {
        double averageRating = ratingService.calculateAverageRating(userId);
        return ResponseEntity.ok(averageRating);
    }

    @GetMapping("/ratings/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Rating>> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }
}
