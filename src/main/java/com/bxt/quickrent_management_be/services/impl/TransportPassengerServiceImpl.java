package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.NotificationType;
import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPassengerMapper;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportPassengerRepository;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.TransportPassengerService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
public class TransportPassengerServiceImpl implements TransportPassengerService {

    private final TransportPassengerRepository transportPassengerRepository;
    private final TransportServiceRepository transportServiceRepository;
    private final UserRepository userRepository;
    private final TransportPassengerMapper transportPassengerMapper;
    private final TransportServiceMapper transportServiceMapper;
    private final NotificationPushService notificationPushService;

    @Override
    public TransportPassengerResponse createTransportPassenger(TransportPassengerRequest request) {
        TransportService transportService = findServiceById(request.getTransportServiceId());
        User user = findUserById(request.getUserId());

        TransportPassenger passenger = transportPassengerMapper.toEntity(request);
        passenger.setTransportService(transportService);
        passenger.setUser(user);

        TransportPassenger saved = transportPassengerRepository.save(passenger);

        Long driverId = transportService.getDriver() != null ? transportService.getDriver().getId() : null;
        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_REQUEST,
                    "Hành khách mới tham gia chuyến",
                    "Có hành khách mới trong chuyến #" + transportService.getId(),
                    "TRANSPORT",
                    transportService.getId()
            );
        }
        notificationPushService.notifyUser(
                user.getId(),
                NotificationType.TRANSPORT_REQUEST,
                "Bạn đã tham gia chuyến đi",
                "Bạn đã tham gia chuyến #" + transportService.getId(),
                "TRANSPORT",
                transportService.getId()
        );

        return transportPassengerMapper.toResponse(saved);
    }

    @Override
    public TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest request) {
        TransportPassenger existingPassenger = findPassengerById(id);

        if (request.getPickupLatitude() != null) existingPassenger.setPickupLatitude(request.getPickupLatitude());
        if (request.getPickupLongitude() != null) existingPassenger.setPickupLongitude(request.getPickupLongitude());
        if (request.getDropoffLatitude() != null) existingPassenger.setDropoffLatitude(request.getDropoffLatitude());
        if (request.getDropoffLongitude() != null) existingPassenger.setDropoffLongitude(request.getDropoffLongitude());

        TransportPassenger saved = transportPassengerRepository.save(existingPassenger);

        TransportService service = saved.getTransportService();
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    "Cập nhật điểm đón/trả",
                    "Hành khách #" + saved.getId() + " đã cập nhật vị trí trong chuyến #" + service.getId(),
                    "TRANSPORT",
                    service.getId()
            );
        }
        notificationPushService.notifyUser(
                saved.getUser().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Cập nhật thông tin hành khách",
                "Thông tin của bạn trong chuyến #" + service.getId() + " đã được cập nhật",
                "TRANSPORT",
                service.getId()
        );

        return transportPassengerMapper.toResponse(saved);
    }

    @Override
    public TransportServiceResponse updateTransportPassengerStatus(Long id, TransportStatus status) {
        TransportPassenger transportPassenger = findPassengerById(id);
        TransportService transportService = transportPassenger.getTransportService();

        transportService.setStatus(status);
        TransportService savedService = transportServiceRepository.save(transportService);

        Long driverId = savedService.getDriver() != null ? savedService.getDriver().getId() : null;
        String title = switch (status) {
            case PENDING -> "Chuyến đang chờ";
            case CONFIRMED -> "Chuyến đã xác nhận";
            case IN_PROGRESS -> "Chuyến đang thực hiện";
            case COMPLETED -> "Chuyến đã hoàn tất";
            case CANCELLED -> "Chuyến đã hủy";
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
                transportPassenger.getUser().getId(),
                NotificationType.TRANSPORT_UPDATE,
                title,
                body,
                "TRANSPORT",
                savedService.getId()
        );

        return transportServiceMapper.toResponse(savedService);
    }

    @Override
    public TransportPassengerResponse getTransportPassengerById(Long id) {
        return transportPassengerMapper.toResponse(findPassengerById(id));
    }

    @Override
    public void deleteTransportPassenger(Long id) {
        TransportPassenger passenger = findPassengerById(id);
        TransportService service = passenger.getTransportService();
        Long driverId = service.getDriver() != null ? service.getDriver().getId() : null;
        Long userId = passenger.getUser().getId();

        transportPassengerRepository.deleteById(id);

        if (driverId != null) {
            notificationPushService.notifyUser(
                    driverId,
                    NotificationType.TRANSPORT_UPDATE,
                    "Hành khách rời chuyến",
                    "Một hành khách đã rời chuyến #" + service.getId(),
                    "TRANSPORT",
                    service.getId()
            );
        }
        notificationPushService.notifyUser(
                userId,
                NotificationType.TRANSPORT_UPDATE,
                "Bạn đã rời chuyến",
                "Bạn đã rời chuyến #" + service.getId(),
                "TRANSPORT",
                service.getId()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransportPassengerResponse> getTransportPassengersOwner(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransportPassenger> passengers =
                transportPassengerRepository.findByServiceDriverId(userId, pageable);
        return passengers.map(transportPassengerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<TransportPassengerResponse> getTransportPassengersRental(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<TransportPassenger> passengers =
                transportPassengerRepository.findByUser_Id(userId, pageable);
        return passengers.map(transportPassengerMapper::toResponse);
    }


    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
    }

    private TransportService findServiceById(Long serviceId) {
        return transportServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Transport service not found with id: " + serviceId));
    }

    private TransportPassenger findPassengerById(Long passengerId) {
        return transportPassengerRepository.findById(passengerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Transport passenger not found with id: " + passengerId));
    }

    @Override
    public TransportPassengerResponse bookRide(TransportPassengerRequest request) {
        TransportService service = transportServiceRepository.findById(request.getTransportServiceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Chuyến đi không tồn tại"));

        if (service.getStatus() != TransportStatus.PENDING) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi không còn nhận đặt chỗ (Trạng thái: " + service.getStatus() + ")");
        }

        if (service.getDriver().getId().equals(request.getUserId())) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể đặt chỗ trên chuyến đi của chính mình");
        }

        long currentBookings = transportPassengerRepository.countByTransportServiceId(service.getId());
        if (currentBookings >= service.getAvailableSeat()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Chuyến đi đã hết chỗ (" + currentBookings + "/" + service.getAvailableSeat() + ")");
        }

        boolean alreadyBooked = transportPassengerRepository
                .existsByTransportServiceIdAndUserId(service.getId(), request.getUserId());
        if (alreadyBooked) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Bạn đã đặt chỗ trên chuyến này rồi");
        }

        User passengerUser = findUserById(request.getUserId());
        TransportPassenger passenger = transportPassengerMapper.toEntity(request);
        passenger.setTransportService(service);
        passenger.setUser(passengerUser);
        passenger.setCreatedAt(Instant.now());
        TransportPassenger saved = transportPassengerRepository.save(passenger);

        notificationPushService.notifyUser(
                service.getDriver().getId(),
                NotificationType.TRANSPORT_REQUEST,
                "Có người đặt chỗ",
                "Có hành khách mới đặt chỗ trên chuyến đi của bạn",
                "TRANSPORT",
                service.getId()
        );

        return transportPassengerMapper.toResponse(saved);
    }

    @Override
    public void cancelBooking(Long passengerId, Long userId) {
        TransportPassenger passenger = transportPassengerRepository.findById(passengerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Booking không tồn tại"));

        if (!passenger.getUser().getId().equals(userId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS,
                    "Bạn không có quyền hủy booking này");
        }

        TransportService service = transportServiceRepository.findById(passenger.getTransportService().getId())
                .orElseThrow(() -> new BusinessException(ErrorCode.TRANSPORT_NOT_FOUND, "Chuyến đi không tồn tại"));

        if (service.getStatus() == TransportStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST,
                    "Không thể hủy booking của chuyến đi đã hoàn thành");
        }

        transportPassengerRepository.delete(passenger);

        notificationPushService.notifyUser(
                service.getDriver().getId(),
                NotificationType.TRANSPORT_UPDATE,
                "Hành khách hủy booking",
                "Một hành khách đã hủy đặt chỗ trên chuyến đi của bạn",
                "TRANSPORT",
                service.getId()
        );
    }
}
