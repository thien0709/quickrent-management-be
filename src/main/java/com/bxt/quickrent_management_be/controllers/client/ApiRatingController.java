package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/ratings")
@RequiredArgsConstructor
public class ApiRatingController {

    private final RatingService ratingService;

    @PostMapping
    public ResponseEntity<ApiResponse<RatingResponse>> createRating(
            @ModelAttribute @Validated(OnCreate.class) RatingRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RatingResponse rating = ratingService.createRating(request, principal);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo đánh giá thành công", rating));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RatingResponse>> updateRating(
            @PathVariable Long id,
            @ModelAttribute @Valid RatingRequest request,
            @AuthenticationPrincipal JwtPrincipal principal) {
        RatingResponse updated = ratingService.updateRatingResponse(id, request, principal);
        return ResponseEntity.ok(ApiResponse.ok("Rating updated successfully", updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteRating(
            @PathVariable Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        ratingService.deleteRating(id, principal);
        return ResponseEntity.ok(ApiResponse.ok("Rating deleted successfully", null));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RatingResponse>> getRatingById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(ratingService.getRatingResponseById(id)));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<PageResponse<RatingResponse>>> getRatingsByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<RatingResponse> result = ratingService.getRatingsPageByUserId(
                userId,
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/average/{userId}")
    public ResponseEntity<ApiResponse<Double>> calculateAverageRating(@PathVariable Long userId) {
        double averageRating = ratingService.calculateAverageRating(userId);
        return ResponseEntity.ok(ApiResponse.ok(averageRating));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<PageResponse<RatingResponse>>> getAllRatings(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageResponse<RatingResponse> result = ratingService.getAllRatingsPage(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
