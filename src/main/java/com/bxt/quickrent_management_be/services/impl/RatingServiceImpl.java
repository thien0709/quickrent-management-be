package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final RatingMapper ratingMapper;
    private final UserRepository userRepository;
    private final NotificationPushService notificationPushService;

    @Override
    public RatingResponse createRating(RatingRequest request) {
        Rating rating = ratingMapper.toEntity(request);
        User rater = userRepository.findById(request.getRaterId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRaterId()));
        User ratedUser = userRepository.findById(request.getRatedUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRatedUserId()));
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setCreatedAt(Instant.now());
        Rating saved = ratingRepository.save(rating);

        String raterName = (rater.getFullName() != null && !rater.getFullName().isBlank())
                ? rater.getFullName()
                : (rater.getUsername() != null && !rater.getUsername().isBlank() ? rater.getUsername() : ("User#" + rater.getId()));
        String title = "Bạn nhận được đánh giá mới";
        String body = "Từ " + raterName + " - " + saved.getRatingScore() + "★";
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                title,
                body,
                "USER",
                rater.getId()
        );

        return ratingMapper.toResponse(saved);
    }

    @Override
    public Rating updateRating(Long ratingId, RatingRequest request) {
        Rating existing = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Rating not found with id: " + ratingId));

        if (request.getReviewComment() != null) existing.setReviewComment(request.getReviewComment());
        if (request.getRatingScore() != null) existing.setRatingScore(request.getRatingScore());
        existing.setCreatedAt(Instant.now());
        Rating saved = ratingRepository.save(existing);

        User rater = saved.getRater();
        User ratedUser = saved.getRatedUser();
        String raterName = (rater.getFullName() != null && !rater.getFullName().isBlank())
                ? rater.getFullName()
                : (rater.getUsername() != null && !rater.getUsername().isBlank() ? rater.getUsername() : ("User#" + rater.getId()));
        String title = "Đánh giá đã được cập nhật";
        String body = "Từ " + raterName + " - " + saved.getRatingScore() + "★";
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                title,
                body,
                "USER",
                rater.getId()
        );

        return saved;
    }

    @Override
    public Rating getRatingById(Long ratingId) {
        return ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Rating not found with id: " + ratingId));
    }

    @Override
    public void deleteRating(Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Rating not found with id: " + ratingId));
        User rater = rating.getRater();
        User ratedUser = rating.getRatedUser();
        ratingRepository.delete(rating);

        String raterName = (rater.getFullName() != null && !rater.getFullName().isBlank())
                ? rater.getFullName()
                : (rater.getUsername() != null && !rater.getUsername().isBlank() ? rater.getUsername() : ("User#" + rater.getId()));
        String title = "Một đánh giá đã bị xoá";
        String body = "Đánh giá của " + raterName + " đã được xoá";
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                title,
                body,
                "USER",
                rater.getId()
        );
    }

    @Override
    public List<Rating> getRatingsByUserId(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "User not found with id: " + userId));
        return ratingRepository.findByRatedUser(user);
    }

    @Override
    public double calculateAverageRating(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId);
        }
        return ratingRepository.calculateAverageScoreByRatedUserId(userId);
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }
}
