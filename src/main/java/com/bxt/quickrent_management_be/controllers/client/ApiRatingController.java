package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.RatingResponse;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.services.RatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiRatingController {

    @Autowired
    private RatingService ratingService;

    @PostMapping("/ratings")
    public ResponseEntity<?> createRating(@ModelAttribute RatingRequest request) {
        RatingResponse rating= ratingService.createRating(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rating);
    }
    @PatchMapping("/ratings/{id}")
    public ResponseEntity<?> updateRating(@PathVariable Long id, @ModelAttribute RatingRequest request) {
        ratingService.updateRating(id, request);
        return ResponseEntity.ok("Rating updated successfully");
    }
    @DeleteMapping("/ratings/delete/{id}")
    public ResponseEntity<?> deleteRating(@ModelAttribute Long id) {
        ratingService.deleteRating(id);
        return ResponseEntity.ok("Rating deleted successfully");
    }
    @GetMapping("/ratings/get/{id}")
    public ResponseEntity<?> getRatingById(@ModelAttribute Long id) {
        return ResponseEntity.ok(ratingService.getRatingById(id));
    }
    @GetMapping("/ratings/user/{userId}")
    public ResponseEntity<?> getRatingsByUserId(@ModelAttribute Long userId) {
        return ResponseEntity.ok(ratingService.getRatingsByUserId(userId));
    }
    @GetMapping("/ratings/average/{transportServiceId}")
    public ResponseEntity<?> calculateAverageRating(@ModelAttribute Long transportServiceId) {
        double averageRating = ratingService.calculateAverageRating(transportServiceId);
        return ResponseEntity.ok(averageRating);
    }
    @GetMapping("/ratings/all")
    public ResponseEntity<?> getAllRatings() {
        return ResponseEntity.ok(ratingService.getAllRatings());
    }

}
