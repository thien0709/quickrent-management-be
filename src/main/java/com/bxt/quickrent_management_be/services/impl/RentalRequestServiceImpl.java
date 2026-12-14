package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.DepositStatus;
import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.PaymentStatus;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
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
import com.bxt.quickrent_management_be.services.RentalRequestService;
import com.bxt.quickrent_management_be.services.RentalTransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RentalRequestServiceImpl implements RentalRequestService {

    @Autowired
    private RentalRequestRepository rentalRequestRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private RentalRequestMapper rentalRequestMapper;

    @Autowired
    private RentalTransactionService rentalTransactionService;

    @Autowired
    private RentalTransactionRepository rentalTransactionRepository;

    @Autowired
    private NotificationPushService notificationPushService;

    @Override
    public RentalRequestResponse createRentalRequest(RentalRequestRequest requestDto, Long userId) {
        Item item = itemRepository.findById(requestDto.getItemId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));

        User renter = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found"));

        if (item.getOwner().getId().equals(renter.getId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Bạn không thể thuê sản phẩm của chính mình.");
        }

        RentalRequest rentalRequest = rentalRequestMapper.toEntity(requestDto);
        rentalRequest.setItem(item);
        rentalRequest.setRenter(renter);
        rentalRequest.setStatus(RentalStatus.PENDING);
        rentalRequest.setLatFrom(item.getOwner().getLatitude());
        rentalRequest.setLngFrom(item.getOwner().getLongitude());
        rentalRequest.setCreatedAt(Instant.now());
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
    @Transactional(readOnly = true)
    public Page<RentalRequestResponse> getAllRentalRequests(int page, int size, String sort, String direction) {
        Sort sortBy = "asc".equalsIgnoreCase(direction) ? Sort.by(sort).ascending() : Sort.by(sort).descending();
        Pageable pageable = PageRequest.of(page, size, sortBy);

        Page<RentalRequest> result = rentalRequestRepository.findAll(pageable);
        return result.map(rentalRequestMapper::toResponse);
    }

    @Override
    public RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest requestDto) {
        RentalRequest existing = findRequestById(id);
        rentalRequestMapper.updateRentalRequestFromDto(existing, requestDto);
        existing.setUpdatedAt(Instant.now());
        return rentalRequestMapper.toResponse(rentalRequestRepository.save(existing));
    }

    @Override
    public void deleteRentalRequest(Long id) {
        RentalRequest existing = rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));
        rentalRequestRepository.delete(existing);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByUser(Long id, int page, int size) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + id));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByItemOwner(user, pageable);
        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

    @Override
    public Page<RentalRequestResponse> getRentalRequestByRenterUser(Long renterId, int page, int size) {
        User renter = userRepository.findById(renterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + renterId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<RentalRequest> rentalRequestPage = rentalRequestRepository.findByRenter(renter, pageable);
        return rentalRequestPage.map(rentalRequestMapper::toResponse);
    }

    @Override
    public RentalRequestResponse confirmRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        User owner = findUserById(principal.userId());

        if (!request.getItem().getOwner().getId().equals(owner.getId())) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ chủ sở hữu mới có quyền xác nhận.");
        }
        if (request.getStatus() != RentalStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Chỉ có thể xác nhận yêu cầu đang chờ xử lý.");
        }

        request.setStatus(RentalStatus.CONFIRMED);
        request.setUpdatedAt(Instant.now());

        Item item = request.getItem();
        item.setAvailabilityStatus(ItemAvailability.RENTED);
        itemRepository.save(item);

        createTransactionForRequest(request);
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
    public RentalRequestResponse rejectRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        User owner = findUserById(principal.userId());

        if (!request.getItem().getOwner().getId().equals(owner.getId())) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ chủ sở hữu mới có quyền từ chối.");
        }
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
    public RentalRequestResponse cancelRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        User currentUser = findUserById(principal.userId());

        boolean isOwner = request.getItem().getOwner().getId().equals(currentUser.getId());
        boolean isRenter = request.getRenter().getId().equals(currentUser.getId());

        if (!isOwner && !isRenter) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền hủy yêu cầu này.");
        }
        if (request.getStatus() != RentalStatus.PENDING && request.getStatus() != RentalStatus.CONFIRMED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể hủy yêu cầu ở trạng thái này.");
        }

        if (request.getStatus() == RentalStatus.CONFIRMED) {
            request.getItem().setAvailabilityStatus(ItemAvailability.AVAILABLE);
            itemRepository.save(request.getItem());
        }

        request.setStatus(RentalStatus.CANCELLED);
        request.setUpdatedAt(Instant.now());
        RentalRequest saved = rentalRequestRepository.save(request);

        Long toUserId = isOwner ? saved.getRenter().getId() : saved.getItem().getOwner().getId();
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
    public RentalRequestResponse startRental(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        User renter = findUserById(principal.userId());

        if (!request.getRenter().getId().equals(renter.getId())) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ người thuê mới có quyền này.");
        }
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
    public RentalRequestResponse completeRentalRequest(Long id, JwtPrincipal principal) {
        RentalRequest request = findRequestById(id);
        User owner = findUserById(principal.userId());

        if (!request.getItem().getOwner().getId().equals(owner.getId())) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Chỉ chủ sở hữu mới có quyền hoàn thành yêu cầu.");
        }
        if (request.getStatus() != RentalStatus.RETURNED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Yêu cầu phải ở trạng thái 'Đã trả hàng' để hoàn tất.");
        }

        request.setStatus(RentalStatus.COMPLETED);
        request.getItem().setAvailabilityStatus(ItemAvailability.AVAILABLE);
        itemRepository.save(request.getItem());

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

    public List<RentalRequestResponse> getConfirmedRentalRequestsByRenter(Long renterId) {
        User renter = userRepository.findById(renterId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy người dùng với id: " + renterId));
        List<RentalRequest> allRequestEntities = rentalRequestRepository.findAllByRenter(renter);
        return allRequestEntities.stream()
                .filter(request -> RentalStatus.READY_FOR_PICKUP.equals(request.getStatus()))
                .map(rentalRequestMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void createTransactionForRequest(RentalRequest request) {
        if (rentalTransactionRepository.findByRentalRequest(request).isPresent()) {
            return;
        }
        Instant now = Instant.now();
        java.math.BigDecimal deposit = request.getItem().getDepositAmount() != null
                ? request.getItem().getDepositAmount()
                : java.math.BigDecimal.ZERO;

        RentalTransaction transaction = new RentalTransaction();
        transaction.setRentalRequest(request);
        transaction.setTransactionCode(rentalTransactionService.generateTransactionCode());
        transaction.setPaymentMethod(request.getPaymentMethod());
        transaction.setPaymentStatus(PaymentStatus.PENDING);
        transaction.setAmount(request.getTotalPrice());
        transaction.setDepositAmount(deposit);
        transaction.setDepositStatus(deposit.compareTo(java.math.BigDecimal.ZERO) > 0
                ? DepositStatus.HELD
                : DepositStatus.NOT_REQUIRED);
        transaction.setPenaltyAmount(java.math.BigDecimal.ZERO);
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
        }
        rentalRequestRepository.saveAll(conflictingRequests);
    }

    private RentalRequest findRequestById(Long id) {
        return rentalRequestRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Không tìm thấy RentalRequest với id: " + id));
    }

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Không tìm thấy User với id: " + id));
    }
}
