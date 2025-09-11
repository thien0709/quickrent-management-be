package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TransportPassengerServiceImpl implements TransportPassengerService {

    @Autowired private TransportPassengerRepository transportPassengerRepository;
    @Autowired private TransportServiceRepository transportServiceRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private TransportPassengerMapper transportPassengerMapper;
    @Autowired private TransportServiceMapper transportServiceMapper;

    @Override
    public TransportPassengerResponse createTransportPassenger(TransportPassengerRequest request) {
        TransportService transportService = findServiceById(request.getTransportServiceId());
        User user = findUserById(request.getUserId());

        TransportPassenger passenger = transportPassengerMapper.toEntity(request);
        passenger.setTransportService(transportService);
        passenger.setUser(user);

        return transportPassengerMapper.toResponse(transportPassengerRepository.save(passenger));
    }

    @Override
    public TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest request) {
        TransportPassenger existingPassenger = findPassengerById(id);

        if (request.getPickupLatitude() != null) existingPassenger.setPickupLatitude(request.getPickupLatitude());
        if (request.getPickupLongitude() != null) existingPassenger.setPickupLongitude(request.getPickupLongitude());
        if (request.getDropoffLatitude() != null) existingPassenger.setDropoffLatitude(request.getDropoffLatitude());
        if (request.getDropoffLongitude() != null) existingPassenger.setDropoffLongitude(request.getDropoffLongitude());

        return transportPassengerMapper.toResponse(transportPassengerRepository.save(existingPassenger));
    }

    @Override
    public TransportServiceResponse updateTransportPassengerStatus(Long id, TransportStatus status) {
        // Lưu ý: Logic này có vẻ lạ. Cập nhật trạng thái của cả chuyến đi (Service)
        // thông qua một hành khách (Passenger). Cần xem xét lại nghiệp vụ.
        // Tạm thời sửa lỗi để code có thể chạy.
        TransportPassenger transportPassenger = findPassengerById(id);
        TransportService transportService = transportPassenger.getTransportService();
        transportService.setStatus(status);
        transportServiceRepository.save(transportService);

        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportPassengerResponse getTransportPassengerById(Long id) {
        return transportPassengerMapper.toResponse(findPassengerById(id));
    }

    @Override
    public void deleteTransportPassenger(Long id) {
        if (!transportPassengerRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport passenger not found with id: " + id);
        }
        transportPassengerRepository.deleteById(id);
    }
    private User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + userId));
    }

    private TransportService findServiceById(Long serviceId) {
        return transportServiceRepository.findById(serviceId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + serviceId));
    }

    private TransportPassenger findPassengerById(Long passengerId) {
        return transportPassengerRepository.findById(passengerId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport passenger not found with id: " + passengerId));
    }
}