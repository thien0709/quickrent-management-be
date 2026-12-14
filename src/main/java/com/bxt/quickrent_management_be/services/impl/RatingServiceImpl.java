package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.ItemRatingsResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.Rating;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RatingMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RatingRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final RatingMapper ratingMapper;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final RentalRequestRepository rentalRequestRepository;
    private final RentalTransactionRepository rentalTransactionRepository;
    private final TransportServiceRepository transportServiceRepository;
    private final TransportPackageRepository transportPackageRepository;
    private final TransportPassengerRepository transportPassengerRepository;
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

        Item resolvedItem = validateCompletedTransactionAndParticipation(
                transactionType,
                request.getTransactionId(),
                request.getRaterId(),
                request.getRatedUserId(),
                request.getItemId()
        );

        User rater = userRepository.findByIdAndDeletedAtIsNull(request.getRaterId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRaterId()));
        User ratedUser = userRepository.findByIdAndDeletedAtIsNull(request.getRatedUserId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getRatedUserId()));

        if (resolvedItem == null && request.getItemId() != null) {
            resolvedItem = itemRepository.findByIdAndDeletedAtIsNull(request.getItemId())
                    .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found with id: " + request.getItemId()));
        }

        Rating rating = ratingMapper.toEntity(request);
        rating.setTransactionType(transactionType);
        rating.setRater(rater);
        rating.setRatedUser(ratedUser);
        rating.setItem(resolvedItem);
        rating.setCreatedAt(Instant.now());
        Rating saved = ratingRepository.save(rating);

        String raterName = formatDisplayName(rater);
        notificationPushService.notifyUser(
                ratedUser.getId(),
                NotificationType.SYSTEM,
                "Bạn nhận được đánh giá mới",
                "Từ " + raterName + " - " + saved.getRatingScore() + "★",
                NotificationReferenceType.USER,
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
    public ItemRatingsResponse getItemRatings(Long itemId, int page, int size) {
        if (itemRepository.findByIdAndDeletedAtIsNull(itemId).isEmpty()) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found with id: " + itemId);
        }
        Page<RatingResponse> ratingsPage = ratingRepository.findByItemId(
                itemId,
                PageRequest.of(PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size), Sort.by("createdAt").descending())
        ).map(ratingMapper::toResponse);
        double average = ratingRepository.calculateAverageScoreByItemId(itemId);
        return new ItemRatingsResponse(itemId, average, ratingsPage.getTotalElements(), PageResponse.from(ratingsPage));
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

    private Item validateCompletedTransactionAndParticipation(
            TransactionType transactionType,
            Long transactionId,
            Long raterId,
            Long ratedUserId,
            Long requestedItemId) {

        if (transactionId == null || raterId == null || ratedUserId == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thiếu thông tin giao dịch hoặc người tham gia đánh giá.");
        }

        if (transactionType == TransactionType.RENTAL) {
            RentalRequest rentalRequest = rentalTransactionRepository.findById(transactionId)
                    .map(RentalTransaction::getRentalRequest)
                    .or(() -> rentalRequestRepository.findById(transactionId))
                    .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND,
                            "Không tìm thấy giao dịch thuê với id: " + transactionId));

            if (rentalRequest.getStatus() != RentalStatus.COMPLETED) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST,
                        "Chỉ có thể đánh giá sau khi giao dịch thuê đã hoàn tất (COMPLETED).");
            }

            Long ownerId = rentalRequest.getItem().getOwner().getId();
            Long renterId = rentalRequest.getRenter().getId();
            boolean isValidPair = (raterId.equals(renterId) && ratedUserId.equals(ownerId))
                    || (raterId.equals(ownerId) && ratedUserId.equals(renterId));
            if (!isValidPair) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                        "Bạn chỉ có thể đánh giá đối tác trong giao dịch thuê mà bạn tham gia.");
            }

            Item rentedItem = rentalRequest.getItem();
            if (requestedItemId != null && !requestedItemId.equals(rentedItem.getId())) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST,
                        "Sản phẩm được đánh giá không khớp với giao dịch thuê.");
            }
            return rentedItem;
        }

        if (transactionType == TransactionType.TRANSPORT) {
            TransportService trip = transportServiceRepository.findById(transactionId)
                    .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND,
                            "Không tìm thấy chuyến vận chuyển với id: " + transactionId));

            if (trip.getStatus() != TransportStatus.COMPLETED) {
                throw new BusinessException(ErrorCode.INVALID_REQUEST,
                        "Chỉ có thể đánh giá sau khi chuyến vận chuyển đã hoàn tất (COMPLETED).");
            }

            Set<Long> participants = new HashSet<>();
            if (trip.getDriver() != null) {
                participants.add(trip.getDriver().getId());
            }
            for (TransportPassenger p : transportPassengerRepository.findByTransportServiceId(trip.getId())) {
                if (p.getUser() != null) {
                    participants.add(p.getUser().getId());
                }
            }
            for (TransportPackage pkg : transportPackageRepository.findByTransportServiceId(trip.getId())) {
                if (pkg.getSender() != null) {
                    participants.add(pkg.getSender().getId());
                }
                if (pkg.getReceipt() != null) {
                    participants.add(pkg.getReceipt().getId());
                }
            }

            if (!participants.contains(raterId) || !participants.contains(ratedUserId)) {
                throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                        "Bạn chỉ có thể đánh giá người tham gia cùng chuyến vận chuyển.");
            }
            return null;
        }

        throw new BusinessException(ErrorCode.INVALID_REQUEST, "Loại giao dịch đánh giá không hợp lệ.");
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
                NotificationReferenceType.USER,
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
                NotificationReferenceType.USER,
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
