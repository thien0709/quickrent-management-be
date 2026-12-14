package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.DepositStatus;
import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.RentalRequestMapper;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.RentalTransactionRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RentalRequestServiceImpl implements RentalRequestService {

    private static final Set<RentalStatus> ACTIVE_BOOKING_STATUSES = EnumSet.of(
            RentalStatus.CONFIRMED,
            RentalStatus.READY_FOR_PICKUP,
            RentalStatus.RENTING
    );

    private static final Set<RentalStatus> DELETABLE_STATUSES = EnumSet.of(
            RentalStatus.PENDING,
            RentalStatus.REJECTED,
            RentalStatus.CANCELLED
    );

    private final RentalRequestRepository rentalRequestRepository;
    private final UserRepository userRepository;
    private final ItemRepository itemRepository;
    private final RentalRequestMapper rentalRequestMapper;
    private final RentalTransactionService rentalTransactionService;
    private final RentalTransactionRepository rentalTransactionRepository;
    private final NotificationPushService notificationPushService;

    @Override
    @Transactional
    public RentalRequestResponse createRentalRequest(RentalRequestRequest requestDto, Long userId) {
        if (requestDto == null || requestDto.getItemId() == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thiếu thông tin sản phẩm cần thuê.");
        }

        validateTimeWindow(requestDto.getRentalStartTime(), requestDto.getRentalEndTime(), true);

        Item item = itemRepository.findByIdAndDeletedAtIsNull(requestDto.getItemId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Sản phẩm không tồn tại hoặc đã bị xóa."));

        validateItemBookable(item);

        User renter = userRepository.findByIdAndDeletedAtIsNull(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Người dùng không tồn tại hoặc đã bị xóa."));

        if (!Boolean.TRUE.equals(renter.getIsActive())) {
            throw new BusinessException(ErrorCode.ACCOUNT_BLOCKED, "Tài khoản của bạn đã bị khóa.");
        }

        if (item.getOwner().getId().equals(renter.getId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Bạn không thể thuê sản phẩm của chính mình.");
        }

        if (rentalRequestRepository.existsOverlappingRequest(
                item.getId(),
                null,
                ACTIVE_BOOKING_STATUSES,
                requestDto.getRentalStartTime(),
                requestDto.getRentalEndTime())) {
            throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION, "Sản phẩm đã có lịch thuê trùng trong khoảng thời gian này.");
        }

        BigDecimal computedTotalPrice = calculateTotalPrice(
                item.getRentalPricePerHour(),
                requestDto.getRentalStartTime(),
                requestDto.getRentalEndTime());

        Instant now = Instant.now();
        RentalRequest rentalRequest = rentalRequestMapper.toEntity(requestDto);
        rentalRequest.setItem(item);
        rentalRequest.setRenter(renter);
        rentalRequest.setStatus(RentalStatus.PENDING);
        rentalRequest.setTotalPrice(computedTotalPrice);
        rentalRequest.setLatFrom(item.getOwner().getLatitude());
        rentalRequest.setLngFrom(item.getOwner().getLongitude());
        rentalRequest.setCreatedAt(now);
        rentalRequest.setUpdatedAt(now);
        rentalRequest.setPaymentMethod(EnumUtils.parseOrThrow(
                PaymentMethod.class, requestDto.getPaymentMethod(), ErrorCode.INVALID_REQUEST));

        RentalRequest savedRequest = rentalRequestRepository.save(rentalRequest);

        notificationPushService.notifyUser(
                item.getOwner().getId(),
                NotificationType.RENTAL_REQUEST,
                "Yêu cầu thuê mới",
                "Có yêu cầu thuê cho sản phẩm của bạn.",
                "TRANSACTION",
                savedRequest.getId()
        );

        return rentalRequestMapper.toResponse(savedRequest);
    }

    @Override
    public RentalRequestResponse getRentalRequestById(Long id) {
        return rentalRequestMapper.toResponse(findRequestById(id));
    }

    @Override
    public RentalRequestResponse getRentalRequestById(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        SecurityUtils.assertParticipantOrAdmin(
                principal,
                "Bạn không có quyền xem yêu cầu thuê này.",
                request.getRenter().getId(),
                request.getItem().getOwner().getId()
        );
        return rentalRequestMapper.toResponse(request);
    }

    @Override
    public Page<RentalRequestResponse> getAllRentalRequests(int page, int size, String sort, String direction) {
        Sort sortBy = "asc".equalsIgnoreCase(direction) ? Sort.by(sort).ascending() : Sort.by(sort).descending();
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<RentalRequest> result = rentalRequestRepository.findAll(pageable);
        return result.map(rentalRequestMapper::toResponse);
    }

    @Override
    @Transactional
    public RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest requestDto) {
        RentalRequest existing = findRequestById(id);
        return applySafeUpdate(existing, requestDto, false);
    }

    @Override
    @Transactional
    public RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest requestDto, JwtPrincipal principal) {
        RentalRequest existing = findRequestById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                existing.getRenter().getId(),
                "Chỉ người thuê hoặc quản trị viên mới có quyền chỉnh sửa yêu cầu thuê này."
        );
        return applySafeUpdate(existing, requestDto, true);
    }

    @Override
    @Transactional
    public void deleteRentalRequest(Long id) {
        RentalRequest existing = findRequestById(id);
        rentalRequestRepository.delete(existing);
    }

    @Override
    @Transactional
    public void deleteRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest existing = findRequestById(id);
        SecurityUtils.assertParticipantOrAdmin(
                principal,
                "Bạn không có quyền xóa yêu cầu thuê này.",
                existing.getRenter().getId(),
                existing.getItem().getOwner().getId()
        );
        if (!SecurityUtils.isAdmin(principal) && !DELETABLE_STATUSES.contains(existing.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể xóa yêu cầu thuê đang trong quá trình thực hiện hoặc đã hoàn tất.");
        }
        rentalRequestRepository.delete(existing);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByUser(Long id, int page, int size) {
        User user = findUserById(id);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByItemOwner(user, pageable);
        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByRenterUser(Long renterId, int page, int size) {
        User renter = findUserById(renterId);
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByRenter(renter, pageable);
        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

    @Override
    @Transactional
    public RentalRequestResponse confirmRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                request.getItem().getOwner().getId(),
                "Chỉ chủ sở hữu mới có quyền xác nhận."
        );

        Item lockedItem = itemRepository.findByIdAndDeletedAtIsNullForUpdate(request.getItem().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Sản phẩm không tồn tại hoặc đã bị xóa."));

        validateItemBookable(lockedItem);

        if (request.getStatus() != RentalStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể xác nhận yêu cầu đang chờ xử lý.");
        }

        if (rentalRequestRepository.existsOverlappingRequest(
                lockedItem.getId(),
                request.getId(),
                ACTIVE_BOOKING_STATUSES,
                request.getRentalStartTime(),
                request.getRentalEndTime())) {
            throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION, "Khung giờ này đã được xác nhận cho yêu cầu thuê khác.");
        }

        request.setStatus(RentalStatus.CONFIRMED);
        request.setUpdatedAt(Instant.now());

        createTransactionForRequest(request, lockedItem);
        rejectConflictingRequests(request);

        RentalRequest saved = rentalRequestRepository.save(request);

        notificationPushService.notifyUser(
                saved.getRenter().getId(),
                NotificationType.RENTAL_UPDATE,
                "Yêu cầu thuê đã được xác nhận",
                "Chủ sở hữu đã xác nhận yêu cầu của bạn.",
                "TRANSACTION",
                saved.getId()
        );

        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RentalRequestResponse rejectRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                request.getItem().getOwner().getId(),
                "Chỉ chủ sở hữu mới có quyền từ chối."
        );
        if (request.getStatus() != RentalStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể từ chối yêu cầu đang chờ xử lý.");
        }

        request.setStatus(RentalStatus.REJECTED);
        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        notificationPushService.notifyUser(
                saved.getRenter().getId(),
                NotificationType.RENTAL_UPDATE,
                "Yêu cầu thuê bị từ chối",
                "Rất tiếc, yêu cầu của bạn đã bị từ chối.",
                "TRANSACTION",
                saved.getId()
        );

        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RentalRequestResponse cancelRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        Long currentUserId = SecurityUtils.requireUserId(principal);
        Long ownerId = request.getItem().getOwner().getId();
        Long renterId = request.getRenter().getId();

        SecurityUtils.assertParticipantOrAdmin(
                principal,
                "Bạn không có quyền hủy yêu cầu này.",
                ownerId,
                renterId
        );

        if (request.getStatus() != RentalStatus.PENDING && request.getStatus() != RentalStatus.CONFIRMED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể hủy yêu cầu ở trạng thái này.");
        }

        if (request.getStatus() == RentalStatus.CONFIRMED) {
            syncTransactionOnCancel(request);
        }

        request.setStatus(RentalStatus.CANCELLED);
        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        Long toUserId = currentUserId.equals(ownerId) ? renterId : ownerId;
        notificationPushService.notifyUser(
                toUserId,
                NotificationType.RENTAL_UPDATE,
                "Yêu cầu thuê đã bị hủy",
                "Một phía đã hủy yêu cầu thuê.",
                "TRANSACTION",
                saved.getId()
        );

        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RentalRequestResponse startRental(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                request.getRenter().getId(),
                "Chỉ người thuê mới có quyền bắt đầu nhận hàng."
        );
        if (request.getStatus() != RentalStatus.READY_FOR_PICKUP) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể bắt đầu thuê khi sản phẩm chưa sẵn sàng.");
        }

        request.setStatus(RentalStatus.RENTING);
        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        notificationPushService.notifyUser(
                saved.getItem().getOwner().getId(),
                NotificationType.RENTAL_UPDATE,
                "Người thuê đã bắt đầu nhận hàng",
                "Yêu cầu thuê #" + saved.getId() + " đã được bắt đầu.",
                "TRANSACTION",
                saved.getId()
        );

        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public RentalRequestResponse completeRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                request.getItem().getOwner().getId(),
                "Chỉ chủ sở hữu mới có quyền hoàn thành yêu cầu."
        );
        if (request.getStatus() != RentalStatus.RETURNED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Yêu cầu phải ở trạng thái 'Đã trả hàng' để hoàn tất.");
        }

        RentalTransaction tx = rentalTransactionRepository.findByRentalRequest(request)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSACTION_NOT_FOUND, "Không tìm thấy giao dịch cho yêu cầu thuê này."));
        if (tx.getPaymentStatus() != PaymentStatus.PAID) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Giao dịch phải được thanh toán (PAID) trước khi hoàn tất đơn thuê.");
        }

        request.setStatus(RentalStatus.COMPLETED);
        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        notificationPushService.notifyUser(
                saved.getRenter().getId(),
                NotificationType.RENTAL_UPDATE,
                "Hoàn tất giao dịch thuê",
                "Giao dịch của bạn đã hoàn tất. Cảm ơn bạn!",
                "TRANSACTION",
                saved.getId()
        );

        return rentalRequestMapper.toResponse(saved);
    }

    @Override
    public List<RentalRequestResponse> getConfirmedRentalRequestsByRenter(Long renterId) {
        findUserById(renterId);
        List<RentalRequest> readyRequests = rentalRequestRepository.findByRenterIdAndStatus(
                renterId, RentalStatus.READY_FOR_PICKUP);
        return readyRequests.stream()
                .map(rentalRequestMapper::toResponse)
                .collect(Collectors.toList());
    }

    private RentalRequestResponse applySafeUpdate(RentalRequest existing, RentalRequestRequest requestDto, boolean enforcePendingOnly) {
        if (requestDto == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Dữ liệu cập nhật không hợp lệ.");
        }
        if (requestDto.getStatus() != null && !requestDto.getStatus().isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể cập nhật trạng thái trực tiếp qua endpoint này.");
        }
        if (enforcePendingOnly && existing.getStatus() != RentalStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể chỉnh sửa yêu cầu thuê khi đang ở trạng thái PENDING.");
        }

        boolean timeChanged = requestDto.getRentalStartTime() != null || requestDto.getRentalEndTime() != null;
        Instant newStart = requestDto.getRentalStartTime() != null ? requestDto.getRentalStartTime() : existing.getRentalStartTime();
        Instant newEnd = requestDto.getRentalEndTime() != null ? requestDto.getRentalEndTime() : existing.getRentalEndTime();

        if (timeChanged) {
            validateTimeWindow(newStart, newEnd, true);
            if (rentalRequestRepository.existsOverlappingRequest(
                    existing.getItem().getId(),
                    existing.getId(),
                    ACTIVE_BOOKING_STATUSES,
                    newStart,
                    newEnd)) {
                throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION, "Sản phẩm đã có lịch thuê trùng trong khoảng thời gian này.");
            }
        }

        rentalRequestMapper.updateRentalRequestFromDto(existing, requestDto);
        if (requestDto.getPaymentMethod() != null && !requestDto.getPaymentMethod().isBlank()) {
            existing.setPaymentMethod(EnumUtils.parseOrThrow(
                    PaymentMethod.class, requestDto.getPaymentMethod(), ErrorCode.INVALID_REQUEST));
        }
        if (timeChanged) {
            existing.setTotalPrice(calculateTotalPrice(existing.getItem().getRentalPricePerHour(), newStart, newEnd));
        }
        existing.setUpdatedAt(Instant.now());
        return rentalRequestMapper.toResponse(rentalRequestRepository.save(existing));
    }

    private void syncTransactionOnCancel(RentalRequest request) {
        rentalTransactionRepository.findByRentalRequest(request).ifPresent(tx -> {
            if (tx.getPaymentStatus() == PaymentStatus.PAID) {
                tx.setPaymentStatus(PaymentStatus.REFUNDED);
            } else if (tx.getPaymentStatus() == PaymentStatus.PENDING) {
                tx.setPaymentStatus(PaymentStatus.FAILED);
            }
            if (tx.getDepositStatus() == DepositStatus.HELD) {
                tx.setDepositStatus(DepositStatus.REFUNDED);
            }
            tx.setUpdatedAt(Instant.now());
            rentalTransactionRepository.save(tx);
        });
    }

    private void validateTimeWindow(Instant startTime, Instant endTime, boolean disallowPastStart) {
        if (startTime == null || endTime == null) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thời gian bắt đầu và kết thúc thuê không được để trống.");
        }
        if (!endTime.isAfter(startTime)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thời gian kết thúc thuê phải lớn hơn thời gian bắt đầu.");
        }
        if (disallowPastStart && startTime.isBefore(Instant.now())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Thời gian bắt đầu thuê không được nằm trong quá khứ.");
        }
    }

    private void validateItemBookable(Item item) {
        if (!Boolean.TRUE.equals(item.getIsActive())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Sản phẩm hiện đã ngừng hoạt động.");
        }
        if (item.getAvailabilityStatus() == ItemAvailability.UNAVAILABLE) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Sản phẩm hiện không khả dụng để thuê.");
        }
        if (item.getRentalPricePerHour() == null || item.getRentalPricePerHour().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Đơn giá thuê của sản phẩm không hợp lệ.");
        }
    }

    private BigDecimal calculateTotalPrice(BigDecimal pricePerHour, Instant startTime, Instant endTime) {
        long totalSeconds = Duration.between(startTime, endTime).toSeconds();
        long hours = Math.max(1L, (totalSeconds + 3599L) / 3600L);
        return pricePerHour.multiply(BigDecimal.valueOf(hours)).setScale(2, RoundingMode.HALF_UP);
    }

    private void createTransactionForRequest(RentalRequest request, Item item) {
        if (rentalTransactionRepository.findByRentalRequest(request).isPresent()) {
            return;
        }
        Instant now = Instant.now();
        BigDecimal deposit = item.getDepositAmount() != null ? item.getDepositAmount() : BigDecimal.ZERO;

        RentalTransaction transaction = new RentalTransaction();
        transaction.setRentalRequest(request);
        transaction.setTransactionCode(rentalTransactionService.generateTransactionCode());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setPaymentStatus(PaymentStatus.PENDING);
        transaction.setAmount(request.getTotalPrice());
        transaction.setDepositAmount(deposit);
        transaction.setDepositStatus(deposit.compareTo(BigDecimal.ZERO) > 0
                ? DepositStatus.HELD
                : DepositStatus.NOT_REQUIRED);
        transaction.setPenaltyAmount(BigDecimal.ZERO);
        transaction.setCreatedAt(now);
        transaction.setUpdatedAt(now);
        rentalTransactionRepository.save(transaction);
    }

    private void rejectConflictingRequests(RentalRequest confirmedRequest) {
        List<RentalRequest> conflictingRequests = rentalRequestRepository.findConflictingRequests(
                confirmedRequest.getItem().getId(),
                confirmedRequest.getId(),
                confirmedRequest.getRentalStartTime(),
                confirmedRequest.getRentalEndTime()
        );
        for (RentalRequest req : conflictingRequests) {
            req.setStatus(RentalStatus.REJECTED);
            req.setUpdatedAt(Instant.now());
        }
        rentalRequestRepository.saveAll(conflictingRequests);
    }

    private RentalRequest findRequestById(Long id) {
        return rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_REQUEST_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findByIdAndDeletedAtIsNull(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + id));
    }
}
