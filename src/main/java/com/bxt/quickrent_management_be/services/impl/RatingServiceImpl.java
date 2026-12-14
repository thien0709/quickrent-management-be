package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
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
    private final ItemRepository itemRepository;
    private final NotificationPushService notificationPushService;

    @Override
    public RatingResponse createRating(RatingRequest request) {
        TransactionType transactionType = EnumUtils.parseOrThrow(
                TransactionType.class, request.getTransactionType(), ErrorCode.INVALID_REQUEST);

        if (ratingRepository.existsByTransactionTypeAndTransactionIdAndRaterId(
                transactionType, request.getTransactionId(), request.getRaterId())) {
            throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION, "Bạn đã đánh giá giao dịch này rồi");
        }

        User rater = userRepository.findByIdAndDeletedAtIsNull(request.getRaterId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRaterId()));
        User ratedUser = userRepository.findByIdAndDeletedAtIsNull(request.getRatedUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRatedUserId()));

        Item item = null;
        if (request.getItemId() != null) {
            item = itemRepository.findByIdAndDeletedAtIsNull(request.getItemId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found with id: " + request.getItemId()));
        }

        Rating rating = ratingMapper.toEntity(request);
        rating.setTransactionType(transactionType);
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setItem(item);
        rating.setCreatedAt(Instant.now());
        Rating saved = ratingRepository.save(rating);

        String raterName = formatDisplayName(rater);
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                "Bạn nhận được đánh giá mới",
                "Từ " + raterName + " - " + saved.getRatingScore() + "★",
                "USER",
                rater.getId()
        );

        return ratingMapper.toResponse(saved);
    }

    @Override
    public Rating updateRating(Long ratingId, RatingRequest request) {
        Rating existing = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RATING_NOT_FOUND, "Rating not found with id: " + ratingId));

        if (request.getReviewComment() != null) existing.setReviewComment(request.getReviewComment());
        if (request.getRatingScore() != null) existing.setRatingScore(request.getRatingScore());
        existing.setCreatedAt(Instant.now());
        Rating saved = ratingRepository.save(existing);

        User rater = saved.getRater();
        User ratedUser = saved.getRatedUser();
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                "Đánh giá đã được cập nhật",
                "Từ " + formatDisplayName(rater) + " - " + saved.getRatingScore() + "★",
                "USER",
                rater.getId()
        );

        return saved;
    }

    @Override
    @Transactional(readOnly = true)
    public Rating getRatingById(Long ratingId) {
        return ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RATING_NOT_FOUND, "Rating not found with id: " + ratingId));
    }

    @Override
    public void deleteRating(Long ratingId) {
        Rating rating = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RATING_NOT_FOUND, "Rating not found with id: " + ratingId));
        User rater = rating.getRater();
        User ratedUser = rating.getRatedUser();
        ratingRepository.delete(rating);

        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                "Một đánh giá đã bị xoá",
                "Đánh giá của " + formatDisplayName(rater) + " đã được xoá",
                "USER",
                rater.getId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rating> getRatingsByUserId(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        return ratingRepository.findByRatedUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateAverageRating(Long userId) {
        if (userRepository.findByIdAndDeletedAtIsNull(userId).isEmpty()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId);
        }
        return ratingRepository.calculateAverageScoreByRatedUserId(userId);
    }

    @Override
    @Transactional(readOnly = true)
    public double calculateAverageRatingByItemId(Long itemId) {
        if (itemRepository.findByIdAndDeletedAtIsNull(itemId).isEmpty()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found with id: " + itemId);
        }
        return ratingRepository.calculateAverageScoreByItemId(itemId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    private String formatDisplayName(User user) {
        if (user.getFullName() != null && !user.getFullName().isBlank()) {
            return user.getFullName();
        }
        if (user.getUsername() != null && !user.getUsername().isBlank()) {
            return user.getUsername();
        }
        return "User#" + user.getId();
    }
}
