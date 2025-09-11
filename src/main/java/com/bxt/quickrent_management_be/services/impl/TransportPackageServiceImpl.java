package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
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

    @Override
    public TransportPackageResponse createTransportPackage(TransportPackageRequest request) {
        User sender = findUserById(request.getSenderId());
        User receiver = findUserById(request.getReceiptId());
        TransportService service = findServiceById(request.getTransportServiceId());

        TransportPackage transportPackage = transportPackageMapper.toEntity(request);
        transportPackage.setSender(sender);
        transportPackage.setReceipt(receiver);
        transportPackage.setTransportService(service);

        return transportPackageMapper.toResponse(transportPackageRepository.save(transportPackage));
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

        return transportPackageMapper.toResponse(transportPackageRepository.save(existingPackage));
    }


    @Override
    public TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status) {
        TransportPackage transportPackage = findPackageById(id);
        TransportService transportService = transportPackage.getTransportService();

        // Gán trực tiếp Enum, không còn lỗi
        transportService.setStatus(status);

        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public void deleteTransportPackage(Long id) {
        transportPackageRepository.delete(findPackageById(id));
    }

    @Override
    public List<TransportPackageResponse> getAllTransportPackages() {
        return transportPackageMapper.toResponseList(transportPackageRepository.findAll());
    }

    @Override
    public TransportPackageResponse getTransportPackageById(Long id) {
        return transportPackageMapper.toResponse(findPackageById(id));
    }

    // --- CÁC PHƯƠNG THỨC HỖ TRỢ ---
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
}