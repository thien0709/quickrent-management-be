package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.TransportPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@Transactional
public class TransportPackageServiceImpl implements TransportPackageService {
    @Autowired private TransportPackageRepository transportPackageRepository;
    @Autowired private TransportPackageMapper transportPackageMapper;
    @Autowired private TransportServiceMapper transportServiceMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private TransportServiceRepository transportServiceRepository;
    @Autowired private NotificationPushService notificationPushService;

    @Override
    public TransportPackageResponse createTransportPackage(TransportPackageRequest request) {
        User sender = findUserById(request.getSenderId());
        User receiver = findUserById(request.getReceiptId());
        TransportService service = findServiceById(request.getTransportServiceId());

        TransportPackage transportPackage = transportPackageMapper.toEntity(request);
        transportPackage.setSender(sender);
        transportPackage.setReceipt(receiver);
        transportPackage.setTransportService(service);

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
    public TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest request) {
        TransportPackage existingPackage = findPackageById(id);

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
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    "Cập nhật gói hàng",
                    "Gói hàng #" + saved.getId() + " đã được cập nhật trong chuyến #" + service.getId(),
                    "TRANSPORT",
                    service.getId()
            );
        }
        notificationPushService.notifyUser(
                saved.getSender().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Cập nhật gói hàng",
                "Gói hàng #" + saved.getId() + " đã được cập nhật.",
                "TRANSPORT",
                service.getId()
        );
        notificationPushService.notifyUser(
                saved.getReceipt().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Cập nhật gói hàng",
                "Gói hàng #" + saved.getId() + " đã được cập nhật.",
                "TRANSPORT",
                service.getId()
        );

        return transportPackageMapper.toResponse(saved);
    }

    @Override
    public TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status) {
        TransportPackage transportPackage = findPackageById(id);
        TransportService transportService = transportPackage.getTransportService();

        transportService.setStatus(status);
        TransportService savedService = transportServiceRepository.save(transportService);

        Long driverId = savedService.getDriver() != null ? savedService.getDriver().getId() : null;
        String title = switch (status) {
            case PENDING     -> "Chuyến đang chờ";
            case CONFIRMED   -> "Chuyến đã xác nhận";
            case IN_PROGRESS -> "Đang vận chuyển";
            case COMPLETED   -> "Đã giao xong";
            case CANCELLED   -> "Chuyến đã hủy";
        };
        String body = "Trạng thái chuyến #" + savedService.getId() + ": " + status;

        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    title,
                    body,
                    "TRANSPORT",
                    savedService.getId()
            );
        }
        notificationPushService.notifyUser(
                transportPackage.getSender().getId(),
                NotificationType.TRANSPORT_UPDATE,
                title,
                body,
                "TRANSPORT",
                savedService.getId()
        );
        notificationPushService.notifyUser(
                transportPackage.getReceipt().getId(),
                NotificationType.TRANSPORT_UPDATE,
                title,
                body,
                "TRANSPORT",
                savedService.getId()
        );

        return transportServiceMapper.toResponse(savedService);
    }

    @Override
    public void deleteTransportPackage(Long id) {
        TransportPackage p = findPackageById(id);
        TransportService s = p.getTransportService();
        Long driverId = s.getDriver() != null ? s.getDriver().getId() : null;
        Long senderId = p.getSender().getId();
        Long receiverId = p.getReceipt().getId();

        transportPackageRepository.delete(p);

        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    "Gói hàng đã bị xóa",
                    "Một gói hàng trong chuyến #" + s.getId() + " đã bị xóa",
                    "TRANSPORT",
                    s.getId()
            );
        }
        notificationPushService.notifyUser(
                senderId,
                NotificationType.TRANSPORT_UPDATE,
                "Gói hàng đã bị xóa",
                "Gói hàng trong chuyến #" + s.getId() + " đã bị xóa",
                "TRANSPORT",
                s.getId()
        );
        notificationPushService.notifyUser(
                receiverId,
                NotificationType.TRANSPORT_UPDATE,
                "Gói hàng đã bị xóa",
                "Gói hàng trong chuyến #" + s.getId() + " đã bị xóa",
                "TRANSPORT",
                s.getId()
        );
    }

    @Override
    public List<TransportPackageResponse> getAllTransportPackages() {
        return transportPackageMapper.toResponseList(transportPackageRepository.findAll());
    }

    @Override
    public TransportPackageResponse getTransportPackageById(Long id) {
        return transportPackageMapper.toResponse(findPackageById(id));
    }

    @Override
    public Page<TransportPackageResponse> getPackagesBySender(Long aLong, int page, int defaultPageSize) {
        return transportPackageRepository.findBySender_Id(aLong, PageRequest.of(page, defaultPageSize))
                .map(transportPackageMapper::toResponse);
    }

    @Override
    public Page<TransportPackageResponse> getPackagesByReceiver(Long aLong, int page, int defaultPageSize) {
        return transportPackageRepository.findByReceipt_Id(aLong, PageRequest.of(page, defaultPageSize))
                .map(transportPackageMapper::toResponse);
    }

    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
    }

    private TransportService findServiceById(Long serviceId) {
        return transportServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + serviceId));
    }

    private TransportPackage findPackageById(Long packageId) {
        return transportPackageRepository.findById(packageId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport package not found with id: " + packageId));
    }


    @Override
    public TransportPackageResponse requestDelivery(TransportPackageRequest request) {
        TransportService service = transportServiceRepository.findById(request.getTransportServiceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Chuyến đi không tồn tại"));

        if (!"PENDING".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi không còn nhận yêu cầu vận chuyển (Trạng thái: " + service.getStatus() + ")");
        }

        // Cannot send package on own trip
        if (service.getDriver().getId().equals(request.getSenderId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể gửi hàng trên chuyến đi của chính mình");
        }

        TransportPackage pkg = transportPackageMapper.toEntity(request);
        TransportPackage saved = transportPackageRepository.save(pkg);

        // Notify driver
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
    public void cancelDeliveryRequest(Long packageId, Long userId) {
        TransportPackage pkg = transportPackageRepository.findById(packageId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Yêu cầu vận chuyển không tồn tại"));

        // Only sender can cancel
        if (!pkg.getSender().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Bạn không có quyền hủy yêu cầu này");
        }

        // Check service status
        TransportService service = transportServiceRepository.findById(pkg.getTransportService().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Chuyến đi không tồn tại"));

        if ("COMPLETED".equals(service.getStatus())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy yêu cầu của chuyến đi đã hoàn thành");
        }

        // Delete the package request
        transportPackageRepository.delete(pkg);

        // Notify driver
        notificationPushService.notifyUser(
                service.getDriver().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Yêu cầu vận chuyển bị hủy",
                "Một yêu cầu vận chuyển hàng đã bị hủy",
                "TRANSPORT",
                service.getId()
        );
    }
}
