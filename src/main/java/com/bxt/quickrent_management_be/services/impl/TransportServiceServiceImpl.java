package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.enums.NotificationReferenceType;
import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportPassengerMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.NotificationPushService;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class TransportServiceServiceImpl implements TransportServiceService {
    private final TransportServiceRepository transportServiceRepository;
    private final TransportServiceMapper transportServiceMapper;
    private final UserRepository userRepository;
    private final NotificationPushService notificationPushService;
    private final TransportPassengerRepository transportPassengerRepository;
    private final TransportPackageRepository transportPackageRepository;
    private final TransportPackageMapper transportPackageMapper;
    private final TransportPassengerMapper transportPassengerMapper;

    @Override
    public TransportServiceResponse getTransportServiceById(Long id) {
        return transportServiceMapper.toResponse(findServiceById(id));
    }

    @Override
    @Transactional
    public TransportServiceResponse createTransportService(TransportServiceRequest request) {
        User driver = userRepository.findByIdAndDeletedAtIsNull(request.getDriverId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getDriverId()));

        TransportService transportService = transportServiceMapper.toEntity(request);
        transportService.setStatus(TransportStatus.PENDING);
        transportService.setDriver(driver);
        transportService.setCreatedAt(Instant.now());

        transportServiceRepository.save(transportService);

        notificationPushService.notifyUser(
                driver.getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Tạo chuyến đi mới",
                "Bạn đã tạo chuyến đi #" + transportService.getId(),
                "TRANSPORT",
                transportService.getId()
        );

        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    @Transactional
    public TransportServiceResponse createTransportService(TransportServiceRequest request, JwtPrincipal principal) {
        Long authenticatedUserId = SecurityUtils.requireUserId(principal);
        request.setDriverId(authenticatedUserId);
        return createTransportService(request);
    }

    @Override
    @Transactional
    public TransportServiceResponse updateTransportServiceStatus(Long id, TransportStatus status) {
        TransportService transportService = findServiceById(id);
        transportService.setStatus(status);
        transportServiceRepository.save(transportService);

        Long driverId = transportService.getDriver() != null ? transportService.getDriver().getId() : null;
        if (driverId != null) {
            String title;
            String body;
            if (status == TransportStatus.CONFIRMED) {
                title = "Chuyến đi đã được xác nhận";
                body = "Chuyến đi #" + transportService.getId() + " đã được xác nhận";
            } else if (status == TransportStatus.IN_PROGRESS) {
                title = "Chuyến đi đã bắt đầu";
                body = "Chuyến đi #" + transportService.getId() + " đang diễn ra";
            } else if (status == TransportStatus.COMPLETED) {
                title = "Chuyến đi đã hoàn tất";
                body = "Chuyến đi #" + transportService.getId() + " đã hoàn thành";
            } else if (status == TransportStatus.CANCELLED) {
                title = "Chuyến đi đã bị huỷ";
                body = "Chuyến đi #" + transportService.getId() + " đã bị huỷ";
            } else {
                title = "Cập nhật trạng thái chuyến đi";
                body = "Chuyến đi #" + transportService.getId() + " chuyển sang " + status.name();
            }

            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    title,
                    body,
                    "TRANSPORT",
                    transportService.getId()
            );
        }

        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    @Transactional
    public TransportServiceResponse updateTransportService(Long id, TransportServiceRequest request) {
        TransportService existingService = findServiceById(id);
        return applyServiceUpdate(existingService, request);
    }

    @Override
    @Transactional
    public TransportServiceResponse updateTransportService(Long id, TransportServiceRequest request, JwtPrincipal principal) {
        TransportService existingService = findServiceById(id);
        Long driverId = existingService.getDriver() != null ? existingService.getDriver().getId() : null;
        SecurityUtils.assertOwnerOrAdmin(principal, driverId, "Chỉ tài xế hoặc quản trị viên mới có quyền cập nhật chuyến đi này.");

        if (existingService.getStatus() == TransportStatus.COMPLETED || existingService.getStatus() == TransportStatus.CANCELLED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST, "Không thể chỉnh sửa chuyến đi đã hoàn thành hoặc đã hủy.");
        }
        return applyServiceUpdate(existingService, request);
    }

    @Override
    @Transactional
    public void deleteTransportService(Long id) {
        TransportService service = findServiceById(id);
        performDeleteTransportService(service);
    }

    @Override
    @Transactional
    public void deleteTransportService(Long id, JwtPrincipal principal) {
        TransportService service = findServiceById(id);
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        SecurityUtils.assertOwnerOrAdmin(principal, driverId, "Chỉ tài xế hoặc quản trị viên mới có quyền xóa chuyến đi này.");
        performDeleteTransportService(service);
    }

    @Override
    public List<TransportServiceResponse> getAllTransportServices() {
        return transportServiceMapper.toResponseList(transportServiceRepository.findAll());
    }

    @Override
    public PageResponse<TransportServiceResponse> getTransportServicesPage(int page, int size) {
        var pageable = org.springframework.data.domain.PageRequest.of(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size),
                org.springframework.data.domain.Sort.by("createdAt").descending()
        );
        return PageResponse.from(transportServiceRepository.findAll(pageable).map(transportServiceMapper::toResponse));
    }

    @Override
    @Transactional
    public TransportServiceResponse confirmTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể xác nhận chuyến đi");
        }

        if (service.getStatus() != TransportStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chỉ có thể xác nhận chuyến đi đang chờ xử lý");
        }

        if (!hasAnyBookings(serviceId)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chưa có ai đặt chỗ hoặc gửi hàng. Không thể xác nhận chuyến đi trống.");
        }

        service.setStatus(TransportStatus.CONFIRMED);
        TransportService saved = transportServiceRepository.save(service);

        notifyAllBookingUsers(serviceId, "Chuyến đi đã được xác nhận",
                "Tài xế đã xác nhận chuyến đi của bạn");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TransportServiceResponse startTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể bắt đầu chuyến đi");
        }

        if (service.getStatus() != TransportStatus.CONFIRMED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi phải được xác nhận trước khi bắt đầu");
        }

        service.setStatus(TransportStatus.IN_PROGRESS);
        TransportService saved = transportServiceRepository.save(service);

        notifyAllBookingUsers(serviceId, "Chuyến đi đã bắt đầu",
                "Tài xế đã bắt đầu chuyến đi");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TransportServiceResponse completeTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể hoàn thành chuyến đi");
        }

        if (service.getStatus() != TransportStatus.IN_PROGRESS) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi phải đang diễn ra mới có thể hoàn thành");
        }

        service.setStatus(TransportStatus.COMPLETED);
        TransportService saved = transportServiceRepository.save(service);

        notifyAllBookingUsers(serviceId, "Chuyến đi đã hoàn thành",
                "Chuyến đi của bạn đã hoàn thành thành công");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public TransportServiceResponse cancelTrip(Long serviceId, Long driverId, String reason) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể hủy chuyến đi");
        }

        if (service.getStatus() == TransportStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy chuyến đi đã hoàn thành");
        }

        service.setStatus(TransportStatus.CANCELLED);
        TransportService saved = transportServiceRepository.save(service);

        String message = "Chuyến đi đã bị hủy" + (reason != null ? ": " + reason : "");
        notifyAllBookingUsers(serviceId, "Chuyến đi bị hủy", message);

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    public boolean hasAnyBookings(Long serviceId) {
        long passengerCount = transportPassengerRepository.countByTransportServiceId(serviceId);
        long packageCount = transportPackageRepository.countByTransportServiceId(serviceId);
        return (passengerCount + packageCount) > 0;
    }

    @Override
    public List<TransportPackageResponse> getPackagesByServiceId(Long id) {
        List<TransportPackage> packages = transportPackageRepository.findByTransportServiceId(id);
        return packages.stream()
                .map(transportPackageMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransportPackageResponse> getPackagesByServiceId(Long id, JwtPrincipal principal) {
        TransportService service = findServiceById(id);
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        SecurityUtils.assertOwnerOrAdmin(principal, driverId, "Chỉ tài xế hoặc quản trị viên mới có quyền xem danh sách gói hàng của chuyến đi này.");
        return getPackagesByServiceId(id);
    }

    @Override
    public List<TransportPassengerResponse> getPassengersByServiceId(Long id) {
        List<TransportPassenger> passengers = transportPassengerRepository.findByTransportServiceId(id);
        return passengers.stream()
                .map(transportPassengerMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<TransportPassengerResponse> getPassengersByServiceId(Long id, JwtPrincipal principal) {
        TransportService service = findServiceById(id);
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        SecurityUtils.assertOwnerOrAdmin(principal, driverId, "Chỉ tài xế hoặc quản trị viên mới có quyền xem danh sách hành khách của chuyến đi này.");
        return getPassengersByServiceId(id);
    }

    private TransportServiceResponse applyServiceUpdate(TransportService existingService, TransportServiceRequest request) {
        if (request.getFromLatitude() != null) existingService.setFromLatitude(request.getFromLatitude());
        if (request.getFromLongitude() != null) existingService.setFromLongitude(request.getFromLongitude());
        if (request.getToLatitude() != null) existingService.setToLatitude(request.getToLatitude());
        if (request.getToLongitude() != null) existingService.setToLongitude(request.getToLongitude());
        if (request.getDeliveryFee() != null) existingService.setDeliveryFee(request.getDeliveryFee());
        if (StringUtils.hasText(request.getDescription())) existingService.setDescription(request.getDescription());
        if (request.getDepartTime() != null) existingService.setDepartTime(request.getDepartTime());

        transportServiceRepository.save(existingService);

        Long driverId = existingService.getDriver() != null ? existingService.getDriver().getId() : null;
        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    "Chuyến đi đã được cập nhật",
                    "Thông tin chuyến đi #" + existingService.getId() + " vừa thay đổi",
                    "TRANSPORT",
                    existingService.getId()
            );
        }

        return transportServiceMapper.toResponse(existingService);
    }

    private void performDeleteTransportService(TransportService service) {
        try {
            transportServiceRepository.delete(service);
            transportServiceRepository.flush();

            Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
            if (driverId != null) {
                notificationPushService.notifyUser(
                        driverId,
                        NotificationType.TRANSPORT_UPDATE,
                        "Chuyến đi đã bị xoá",
                        "Chuyến đi #" + service.getId() + " đã bị xoá",
                        "TRANSPORT",
                        service.getId()
                );
            }

        } catch (DataIntegrityViolationException | ConstraintViolationException | PersistenceException ex) {
            throw new BusinessException(
                    ErrorCode.CONSTRAINT_VIOLATION,
                    "Không thể xóa dịch vụ vì còn dữ liệu liên quan (gói hàng/hành khách). " +
                            "Vui lòng xóa/cập nhật các bản ghi liên quan trước."
            );
        }
    }

    private TransportService findServiceById(Long id) {
        return transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Transport service not found with id: " + id));
    }

    private void notifyAllBookingUsers(Long serviceId, String title, String message) {
        List<TransportPassenger> passengers = transportPassengerRepository.findByTransportServiceId(serviceId);
        passengers.forEach(p -> notificationPushService.notifyUser(
                p.getUser().getId(),
                NotificationType.TRANSPORT_UPDATE,
                title,
                message,
                NotificationReferenceType.TRANSPORT,
                serviceId
        ));

        List<TransportPackage> packages = transportPackageRepository.findByTransportServiceId(serviceId);
        packages.forEach(p -> notificationPushService.notifyUser(
                p.getSender().getId(),
                NotificationType.TRANSPORT_UPDATE,
                title,
                message,
                NotificationReferenceType.TRANSPORT,
                p.getId()
        ));
    }
}
