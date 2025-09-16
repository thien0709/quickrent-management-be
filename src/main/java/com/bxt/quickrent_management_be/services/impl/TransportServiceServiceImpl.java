package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import org.springframework.beans.factory.annotation.Autowired;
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

        transportServiceRepository.delete(service);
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
    public Page<TransportServiceResponse> getServicesByDriver(Long driverId, int page, int size) {
        User driver = userRepository.findById(driverId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + driverId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TransportService> services = transportServiceRepository.findByDriver(driver, pageable);
        return services.map(transportServiceMapper::toResponse);
    }

    @Override
    public Page<TransportServiceResponse> getServicesByParticipant(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TransportService> services = transportServiceRepository.findServicesByParticipant(user, pageable);
        return services.map(transportServiceMapper::toResponse);
    }
    @Override
    public Page<TransportServiceResponse> getServicesBySender(Long senderId, int page, int size) {
        User sender = userRepository.findById(senderId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + senderId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TransportPackage> packages = transportPackageRepository.findBySender(sender, pageable);
        List<TransportService> services = packages.getContent().stream()
                .map(TransportPackage::getTransportService)
                .collect(Collectors.toList());

        return new PageImpl<>(transportServiceMapper.toResponseList(services), pageable, packages.getTotalElements());
    }

    @Override
    public Page<TransportServiceResponse> getServicesByReceiver(Long receiverId, int page, int size) {
        User receiver = userRepository.findById(receiverId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + receiverId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TransportPackage> packages = transportPackageRepository.findByReceipt(receiver, pageable);
        List<TransportService> services = packages.getContent().stream()
                .map(TransportPackage::getTransportService)
                .collect(Collectors.toList());

        return new PageImpl<>(transportServiceMapper.toResponseList(services), pageable, packages.getTotalElements());
    }

    @Override
    public Page<TransportServiceResponse> getServicesAsPassenger(Long userId, int page, int size) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<TransportPassenger> passengers = transportPassengerRepository.findByUser(user, pageable);
        List<TransportService> services = passengers.getContent().stream()
                .map(TransportPassenger::getTransportService)
                .collect(Collectors.toList());

        return new PageImpl<>(transportServiceMapper.toResponseList(services), pageable, passengers.getTotalElements());
    }
}
