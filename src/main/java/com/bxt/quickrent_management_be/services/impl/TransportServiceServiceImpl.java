package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportServiceMapper;
import com.bxt.quickrent_management_be.repositories.TransportServiceRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.TransportServiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
public class TransportServiceServiceImpl implements TransportServiceService {
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Autowired
    private TransportServiceMapper transportServiceMapper;
    @Autowired
    private UserRepository userRepository;

    @Override
    public TransportServiceResponse getTransportServiceById(Long id) {
        return transportServiceMapper.toResponse(findServiceById(id));
    }

    @Override
    public TransportServiceResponse createTransportService(TransportServiceRequest request) {
        User driver = userRepository.findById(request.getDriverId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + request.getDriverId()));

        TransportService transportService = transportServiceMapper.toEntity(request);

        // SỬA LỖI Ở ĐÂY: Gán bằng Enum
        transportService.setStatus(TransportStatus.PENDING);
        transportService.setDriver(driver);
        transportService.setCreatedAt(Instant.now());

        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportServiceResponse updateTransportServiceStatus(Long id, TransportStatus status) {
        TransportService transportService = findServiceById(id);
        transportService.setStatus(status);

        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportServiceResponse updateTransportService(Long id, TransportServiceRequest request) {
        TransportService existingService = findServiceById(id);

        // Cập nhật các trường nếu có giá trị mới
        if (request.getFromLatitude() != null) existingService.setFromLatitude(request.getFromLatitude());
        if (request.getFromLongitude() != null) existingService.setFromLongitude(request.getFromLongitude());
        if (request.getToLatitude() != null) existingService.setToLatitude(request.getToLatitude());
        if (request.getToLongitude() != null) existingService.setToLongitude(request.getToLongitude());
        if (request.getDeliveryFee() != null) existingService.setDeliveryFee(request.getDeliveryFee());
        if (StringUtils.hasText(request.getDescription())) existingService.setDescription(request.getDescription());
        if (request.getDepartTime() != null) existingService.setDepartTime(request.getDepartTime());

        transportServiceRepository.save(existingService);
        return transportServiceMapper.toResponse(existingService);
    }

    @Override
    public void deleteTransportService(Long id) {
        transportServiceRepository.delete(findServiceById(id));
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

}