package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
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
import com.bxt.quickrent_management_be.services.TransportServiceService;
import jakarta.persistence.PersistenceException;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class TransportServiceServiceImpl implements TransportServiceService {
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Autowired
    private TransportServiceMapper transportServiceMapper;
    @Autowired
    private UserRepository userRepository;

    @Autowired
    private NotificationPushService notificationPushService;
    @Autowired
    private TransportPassengerRepository transportPassengerRepository;
    @Autowired
    private TransportPackageRepository transportPackageRepository;
    @Autowired
    private TransportPackageMapper transportPackageMapper;
    @Autowired
    private TransportPassengerMapper transportPassengerMapper;

    @Override
    public TransportServiceResponse getTransportServiceById(Long id) {
        return transportServiceMapper.toResponse(findServiceById(id));
    }

    @Override
    public TransportServiceResponse createTransportService(TransportServiceRequest request) {
        User driver = userRepository.findById(request.getDriverId())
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
    public TransportServiceResponse updateTransportService(Long id, TransportServiceRequest request) {
        TransportService existingService = findServiceById(id);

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

    @Override
    public void deleteTransportService(Long id) {
        TransportService service = findServiceById(id);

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

    @Override
    public List<TransportServiceResponse> getAllTransportServices() {
        return transportServiceMapper.toResponseList(transportServiceRepository.findAll());
    }

    private TransportService findServiceById(Long id) {
        return transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + id));
    }

    @Override
    public TransportServiceResponse confirmTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        // Validate driver permissions
        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể xác nhận chuyến đi");
        }

        // Validate current status
        if (!"PENDING".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chỉ có thể xác nhận chuyến đi đang chờ xử lý");
        }

        // Check if there are any bookings
        if (!hasAnyBookings(serviceId)) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chưa có ai đặt chỗ hoặc gửi hàng. Không thể xác nhận chuyến đi trống.");
        }

        service.setStatus(TransportStatus.valueOf("CONFIRMED"));
        TransportService saved = transportServiceRepository.save(service);

        // Notify all booking users
        notifyAllBookingUsers(serviceId, "Chuyến đi đã được xác nhận",
                "Tài xế đã xác nhận chuyến đi của bạn");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    public TransportServiceResponse startTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể bắt đầu chuyến đi");
        }

        if (!"CONFIRMED".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi phải được xác nhận trước khi bắt đầu");
        }

        service.setStatus(TransportStatus.valueOf("IN_PROGRESS"));
        TransportService saved = transportServiceRepository.save(service);

        notifyAllBookingUsers(serviceId, "Chuyến đi đã bắt đầu",
                "Tài xế đã bắt đầu chuyến đi");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    public TransportServiceResponse completeTrip(Long serviceId, Long driverId) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể hoàn thành chuyến đi");
        }

        if (!"IN_PROGRESS".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi phải đang diễn ra mới có thể hoàn thành");
        }

        service.setStatus(TransportStatus.valueOf("COMPLETED"));
        TransportService saved = transportServiceRepository.save(service);

        notifyAllBookingUsers(serviceId, "Chuyến đi đã hoàn thành",
                "Chuyến đi của bạn đã hoàn thành thành công");

        return transportServiceMapper.toResponse(saved);
    }

    @Override
    public TransportServiceResponse cancelTrip(Long serviceId, Long driverId, String reason) {
        TransportService service = findServiceById(serviceId);

        if (!service.getDriver().getId().equals(driverId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Chỉ tài xế mới có thể hủy chuyến đi");
        }

        if ("COMPLETED".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy chuyến đi đã hoàn thành");
        }

        service.setStatus(TransportStatus.valueOf("CANCELLED"));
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
    public List<TransportPassengerResponse> getPassengersByServiceId(Long id) {
        List<TransportPassenger> passengers = transportPassengerRepository.findByTransportServiceId(id);
        return passengers.stream()
                .map(transportPassengerMapper::toResponse)
                .collect(Collectors.toList());
    }

    private void notifyAllBookingUsers(Long serviceId, String title, String message) {
        List<TransportPassenger> passengers = transportPassengerRepository.findByTransportServiceId(serviceId);
        passengers.forEach(p -> {
            notificationPushService.notifyUser(
                    p.getUser().getId(),
                    NotificationType.TRANSPORT_UPDATE,
                    title,
                    message,
                    "TRANSPORT",
                    serviceId
            );
        });

        List<TransportPackage> packages = transportPackageRepository.findByTransportServiceId(serviceId);
        packages.forEach(p -> {
            notificationPushService.notifyUser(
                    p.getSender().getId(),
                    NotificationType.TRANSPORT_UPDATE,
                    title,
                    message,
                    "TRANSPORT_PACKAGE",
                    p.getId()
            );
        });
    }


}
