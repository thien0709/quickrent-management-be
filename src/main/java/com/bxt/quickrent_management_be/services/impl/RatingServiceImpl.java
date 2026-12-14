package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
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
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final RatingMapper ratingMapper;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final NotificationPushService notificationPushService;

    @Override
    @Transactional
    public RatingResponse createRating(RatingRequest request) {
        TransactionType transactionType = EnumUtils.parseOrThrow(
                TransactionType.class, request.getTransactionType(), ErrorCode.INVALID_REQUEST);

        if (request.getRaterId() != null && request.getRaterId().equals(request.getRatedUserId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Bạn không thể tự đánh giá chính mình");
        }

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
    @Transactional
    public RatingResponse createRating(RatingRequest request, JwtPrincipal principal) {
        Long authenticatedUserId = SecurityUtils.requireUserId(principal);
        request.setRaterId(authenticatedUserId);
        return createRating(request);
    }

    @Override
    @Transactional
    public Rating updateRating(Long ratingId, RatingRequest request) {
        Rating existing = findRatingById(ratingId);
        return applyRatingUpdate(existing, request);
    }

    @Override
    @Transactional
    public Rating updateRating(Long ratingId, RatingRequest request, JwtPrincipal principal) {
        Rating existing = findRatingById(ratingId);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                existing.getRater().getId(),
                "Bạn không có quyền chỉnh sửa đánh giá của người khác"
        );
        return applyRatingUpdate(existing, request);
    }

    @Override
    @Transactional
    public RatingResponse updateRatingResponse(Long ratingId, RatingRequest request, JwtPrincipal principal) {
        return ratingMapper.toResponse(updateRating(ratingId, request, principal));
    }

    @Override
    public Rating getRatingById(Long ratingId) {
        return findRatingById(ratingId);
    }

    @Override
    public RatingResponse getRatingResponseById(Long ratingId) {
        return ratingMapper.toResponse(findRatingById(ratingId));
    }

    @Override
    @Transactional
    public void deleteRating(Long ratingId) {
        Rating rating = findRatingById(ratingId);
        performDeleteRating(rating);
    }

    @Override
    @Transactional
    public void deleteRating(Long ratingId, JwtPrincipal principal) {
        Rating rating = findRatingById(ratingId);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                rating.getRater().getId(),
                "Bạn không có quyền xóa đánh giá của người khác"
        );
        performDeleteRating(rating);
    }

    @Override
    public List<Rating> getRatingsByUserId(Long userId) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        return ratingRepository.findByRatedUser(user);
    }

    @Override
    public PageResponse<RatingResponse> getRatingsPageByUserId(Long userId, int page, int size) {
        User user = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        Page<RatingResponse> result = ratingRepository.findByRatedUser(
                user,
                PageRequest.of(PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size), Sort.by("createdAt").descending())
        ).map(ratingMapper::toResponse);
        return PageResponse.from(result);
    }

    @Override
    public double calculateAverageRating(Long userId) {
        if (userRepository.findByIdAndDeletedAtIsNull(userId).isEmpty()) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId);
        }
        return ratingRepository.calculateAverageScoreByRatedUserId(userId);
    }

    @Override
    public double calculateAverageRatingByItemId(Long itemId) {
        if (itemRepository.findByIdAndDeletedAtIsNull(itemId).isEmpty()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found with id: " + itemId);
        }
        return ratingRepository.calculateAverageScoreByItemId(itemId);
    }

    @Override
    public List<Rating> getAllRatings() {
        return ratingRepository.findAll();
    }

    @Override
    public PageResponse<RatingResponse> getAllRatingsPage(int page, int size) {
        Page<RatingResponse> result = ratingRepository.findAll(
                PageRequest.of(PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size), Sort.by("createdAt").descending())
        ).map(ratingMapper::toResponse);
        return PageResponse.from(result);
    }

    private Rating applyRatingUpdate(Rating existing, RatingRequest request) {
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

    private void performDeleteRating(Rating rating) {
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

    private Rating findRatingById(Long ratingId) {
        return ratingRepository.findById(ratingId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RATING_NOT_FOUND, "Rating not found with id: " + ratingId));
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
