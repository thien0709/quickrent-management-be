package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.RentalRequestRepository;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TransportPackageServiceImpl implements TransportPackageService {
    private final TransportPackageRepository transportPackageRepository;
    private final TransportPackageMapper transportPackageMapper;
    private final TransportServiceMapper transportServiceMapper;
    private final UserRepository userRepository;
    private final TransportServiceRepository transportServiceRepository;
    private final RentalRequestRepository rentalRequestRepository;
    private final NotificationPushService notificationPushService;

    @Override
    @Transactional
    public TransportPackageResponse createTransportPackage(TransportPackageRequest request) {
        User sender = findUserById(request.getSenderId());
        User receiver = findUserById(request.getReceiptId());
        TransportService service = findServiceById(request.getTransportServiceId());
        RentalRequest rentalRequest = resolveOptionalRentalRequest(request.getRentalRequestId());

        TransportPackage transportPackage = transportPackageMapper.toEntity(request);
        transportPackage.setSender(sender);
        transportPackage.setReceipt(receiver);
        transportPackage.setTransportService(service);
        transportPackage.setRentalRequest(rentalRequest);
        transportPackage.setCreatedAt(Instant.now());

        TransportPackage saved = transportPackageRepository.save(transportPackage);

        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_REQUEST,
                    "Gói hàng mới",
                    "Có gói hàng mới trong chuyến #" + service.getId(),
                    "TRANSPORT",
                    service.getId()
            );
        }
        notificationPushService.notifyUser(
                sender.getId(),
                NotificationType.TRANSPORT_REQUEST,
                "Đã tạo gói hàng",
                "Gói hàng của bạn đã được tạo trong chuyến #" + service.getId(),
                "TRANSPORT",
                service.getId()
        );
        notificationPushService.notifyUser(
                receiver.getId(),
                NotificationType.TRANSPORT_REQUEST,
                "Sắp nhận gói hàng",
                "Bạn sẽ nhận gói hàng từ chuyến #" + service.getId(),
                "TRANSPORT",
                service.getId()
        );

        return transportPackageMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest request) {
        TransportPackage existingPackage = findPackageById(id);
        return applyPackageUpdate(existingPackage, request);
    }

    @Override
    @Transactional
    public TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest request, JwtPrincipal principal) {
        TransportPackage existingPackage = findPackageById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                existingPackage.getSender().getId(),
                "Chỉ người gửi hoặc quản trị viên mới có quyền cập nhật gói hàng này."
        );
        TransportStatus serviceStatus = existingPackage.getTransportService().getStatus();
        if (serviceStatus == TransportStatus.COMPLETED || serviceStatus == TransportStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể chỉnh sửa gói hàng khi chuyến đi đã hoàn thành hoặc đã hủy.");
        }
        return applyPackageUpdate(existingPackage, request);
    }

    @Override
    @Transactional
    public TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status) {
        TransportPackage transportPackage = findPackageById(id);
        TransportService transportService = transportPackage.getTransportService();

        transportService.setStatus(status);
        TransportService savedService = transportServiceRepository.save(transportService);

        Long driverId = savedService.getDriver() != null ? savedService.getDriver().getId() : null;
        String title = switch (status) {
            case PENDING -> "Chuyến đang chờ";
            case CONFIRMED -> "Chuyến đã xác nhận";
            case IN_PROGRESS -> "Đang vận chuyển";
            case COMPLETED -> "Đã giao xong";
            case CANCELLED -> "Chuyến đã hủy";
        };
        String body = "Trạng thái chuyến #" + savedService.getId() + ": " + status;

        if (driverId != null) {
            notificationPushService.notifyUser(driverId, NotificationType.TRANSPORT_UPDATE, title, body, "TRANSPORT", savedService.getId());
        }
        notificationPushService.notifyUser(transportPackage.getSender().getId(), NotificationType.TRANSPORT_UPDATE, title, body, "TRANSPORT", savedService.getId());
        notificationPushService.notifyUser(transportPackage.getReceipt().getId(), NotificationType.TRANSPORT_UPDATE, title, body, "TRANSPORT", savedService.getId());

        return transportServiceMapper.toResponse(savedService);
    }

    @Override
    @Transactional
    public void deleteTransportPackage(Long id) {
        TransportPackage p = findPackageById(id);
        performDeletePackage(p);
    }

    @Override
    @Transactional
    public void deleteTransportPackage(Long id, JwtPrincipal principal) {
        TransportPackage p = findPackageById(id);
        SecurityUtils.assertOwnerOrAdmin(
                principal,
                p.getSender().getId(),
                "Chỉ người gửi hoặc quản trị viên mới có quyền xóa gói hàng này."
        );
        if (p.getTransportService().getStatus() == TransportStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể xóa gói hàng của chuyến đi đã hoàn thành.");
        }
        performDeletePackage(p);
    }

    @Override
    public List<TransportPackageResponse> getAllTransportPackages() {
        return transportPackageMapper.toResponseList(transportPackageRepository.findAll());
    }

    @Override
    public PageResponse<TransportPackageResponse> getTransportPackagesPage(int page, int size) {
        var pageable = PageRequest.of(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size),
                org.springframework.data.domain.Sort.by("createdAt").descending()
        );
        return PageResponse.from(transportPackageRepository.findAll(pageable).map(transportPackageMapper::toResponse));
    }

    @Override
    public TransportPackageResponse getTransportPackageById(Long id) {
        return transportPackageMapper.toResponse(findPackageById(id));
    }

    @Override
    public TransportPackageResponse getTransportPackageById(Long id, JwtPrincipal principal) {
        TransportPackage pkg = findPackageById(id);
        Long driverId = pkg.getTransportService() != null && pkg.getTransportService().getDriver() != null
                ? pkg.getTransportService().getDriver().getId()
                : null;
        SecurityUtils.assertParticipantOrAdmin(
                principal,
                "Bạn không có quyền xem thông tin gói hàng này.",
                pkg.getSender().getId(),
                pkg.getReceipt().getId(),
                driverId
        );
        return transportPackageMapper.toResponse(pkg);
    }

    @Override
    public Page<TransportPackageResponse> getPackagesBySender(Long senderId, int page, int defaultPageSize) {
        return transportPackageRepository.findBySender_Id(senderId, PageRequest.of(page, defaultPageSize))
                .map(transportPackageMapper::toResponse);
    }

    @Override
    public Page<TransportPackageResponse> getPackagesByReceiver(Long receiverId, int page, int defaultPageSize) {
        return transportPackageRepository.findByReceipt_Id(receiverId, PageRequest.of(page, defaultPageSize))
                .map(transportPackageMapper::toResponse);
    }

    @Override
    @Transactional
    public TransportPackageResponse requestDelivery(TransportPackageRequest request) {
        TransportService service = transportServiceRepository.findById(request.getTransportServiceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Chuyến đi không tồn tại"));

        if (service.getStatus() != TransportStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi không còn nhận yêu cầu vận chuyển (Trạng thái: " + service.getStatus() + ")");
        }

        if (service.getDriver().getId().equals(request.getSenderId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể gửi hàng trên chuyến đi của chính mình");
        }

        User sender = findUserById(request.getSenderId());
        User receiver = findUserById(request.getReceiptId());
        RentalRequest rentalRequest = resolveOptionalRentalRequest(request.getRentalRequestId());

        TransportPackage pkg = transportPackageMapper.toEntity(request);
        pkg.setTransportService(service);
        pkg.setSender(sender);
        pkg.setReceipt(receiver);
        pkg.setRentalRequest(rentalRequest);
        pkg.setCreatedAt(Instant.now());
        TransportPackage saved = transportPackageRepository.save(pkg);

        notificationPushService.notifyUser(
                service.getDriver().getId(),
                NotificationType.TRANSPORT_REQUEST,
                "Yêu cầu vận chuyển hàng",
                "Có yêu cầu vận chuyển hàng mới trên chuyến đi của bạn",
                "TRANSPORT",
                service.getId()
        );

        return transportPackageMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void cancelDeliveryRequest(Long packageId, Long userId) {
        TransportPackage pkg = transportPackageRepository.findById(packageId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Yêu cầu vận chuyển không tồn tại"));

        if (!pkg.getSender().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Bạn không có quyền hủy yêu cầu này");
        }

        TransportService service = transportServiceRepository.findById(pkg.getTransportService().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Chuyến đi không tồn tại"));

        if (service.getStatus() == TransportStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy yêu cầu của chuyến đi đã hoàn thành");
        }

        transportPackageRepository.delete(pkg);

        notificationPushService.notifyUser(
                service.getDriver().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Yêu cầu vận chuyển bị hủy",
                "Một yêu cầu vận chuyển hàng đã bị hủy",
                "TRANSPORT",
                service.getId()
        );
    }

    private TransportPackageResponse applyPackageUpdate(TransportPackage existingPackage, TransportPackageRequest request) {
        if (request.getFromLatitude() != null) existingPackage.setFromLatitude(request.getFromLatitude());
        if (request.getFromLongitude() != null) existingPackage.setFromLongitude(request.getFromLongitude());
        if (request.getToLatitude() != null) existingPackage.setToLatitude(request.getToLatitude());
        if (request.getToLongitude() != null) existingPackage.setToLongitude(request.getToLongitude());
        if (StringUtils.hasText(request.getPackageDescription())) existingPackage.setPackageDescription(request.getPackageDescription());
        if (request.getPackageWeight() != null) existingPackage.setPackageWeight(request.getPackageWeight());

        TransportPackage saved = transportPackageRepository.save(existingPackage);

        TransportService service = saved.getTransportService();
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        if (driverId != null) {
            notificationPushService.notifyUser(driverId, NotificationType.TRANSPORT_UPDATE, "Cập nhật gói hàng",
                    "Gói hàng #" + saved.getId() + " đã được cập nhật trong chuyến #" + service.getId(), "TRANSPORT", service.getId());
        }
        notificationPushService.notifyUser(saved.getSender().getId(), NotificationType.TRANSPORT_UPDATE, "Cập nhật gói hàng",
                "Gói hàng #" + saved.getId() + " đã được cập nhật.", "TRANSPORT", service.getId());
        notificationPushService.notifyUser(saved.getReceipt().getId(), NotificationType.TRANSPORT_UPDATE, "Cập nhật gói hàng",
                "Gói hàng #" + saved.getId() + " đã được cập nhật.", "TRANSPORT", service.getId());

        return transportPackageMapper.toResponse(saved);
    }

    private void performDeletePackage(TransportPackage p) {
        TransportService s = p.getTransportService();
        Long driverId = s.getDriver() != null ? s.getDriver().getId() : null;
        Long senderId = p.getSender().getId();
        Long receiverId = p.getReceipt().getId();

        transportPackageRepository.delete(p);

        if (driverId != null) {
            notificationPushService.notifyUser(driverId, NotificationType.TRANSPORT_UPDATE, "Gói hàng đã bị xóa",
                    "Một gói hàng trong chuyến #" + s.getId() + " đã bị xóa", "TRANSPORT", s.getId());
        }
        notificationPushService.notifyUser(senderId, NotificationType.TRANSPORT_UPDATE, "Gói hàng đã bị xóa",
                "Gói hàng trong chuyến #" + s.getId() + " đã bị xóa", "TRANSPORT", s.getId());
        notificationPushService.notifyUser(receiverId, NotificationType.TRANSPORT_UPDATE, "Gói hàng đã bị xóa",
                "Gói hàng trong chuyến #" + s.getId() + " đã bị xóa", "TRANSPORT", s.getId());
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
    }

    private TransportService findServiceById(Long serviceId) {
        return transportServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Transport service not found with id: " + serviceId));
    }

    private TransportPackage findPackageById(Long packageId) {
        return transportPackageRepository.findById(packageId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Transport package not found with id: " + packageId));
    }

    private RentalRequest resolveOptionalRentalRequest(Long rentalRequestId) {
        if (rentalRequestId == null) {
            return null;
        }
        return rentalRequestRepository.findById(rentalRequestId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RENTAL_REQUEST_NOT_FOUND,
                        "RentalRequest not found with id: " + rentalRequestId));
    }
}
