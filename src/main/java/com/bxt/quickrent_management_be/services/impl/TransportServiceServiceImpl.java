package com.bxt.quickrent_management_be.services.impl;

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
import com.bxt.quickrent_management_be.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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
        TransportService transportService = transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND,"Transport service not found with id: " + id));
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportServiceResponse createTransportService(TransportServiceRequest request) {
        User u = userRepository.findById(request.getDriverId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND,"User not found with id: " + request.getDriverId()));
        TransportService transportService = transportServiceMapper.toEntity(request);
        transportService.setStatus("PENDING");
        transportService.setDriver(u);
        transportService.setCreatedAt(Instant.now());
        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportServiceResponse updateTransportServiceStatus(Long id, String status) {
        TransportService transportService = transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + id));
        transportService.setStatus(status);
        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportServiceResponse updateTransportService(Long id, TransportServiceRequest transportService) {
        TransportService existingTransportService = transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + id));
        if(transportService.getFromLatitude() != null) {
            existingTransportService.setFromLatitude(transportService.getFromLatitude());
        }
        if(transportService.getFromLongitude() != null) {
            existingTransportService.setFromLongitude(transportService.getFromLongitude());
        }
        if(transportService.getToLatitude() != null) {
            existingTransportService.setToLatitude(transportService.getToLatitude());
        }
        if(transportService.getToLongitude() != null) {
            existingTransportService.setToLongitude(transportService.getToLongitude());
        }
        if(transportService.getDeliveryFee() != null) {
            existingTransportService.setDeliveryFee(transportService.getDeliveryFee());
        }
        if(transportService.getDescription() != null) {
            existingTransportService.setDescription(transportService.getDescription());
        }
        if(transportService.getDepartTime() != null) {
            existingTransportService.setDepartTime(transportService.getDepartTime());
        }

        transportServiceRepository.save(existingTransportService);
        return transportServiceMapper.toResponse(existingTransportService);
    }

    @Override
    public void deleteTransportService(Long id) {
        TransportService transportService = transportServiceRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + id));
        transportServiceRepository.delete(transportService);

    }

    @Override
    public List<TransportServiceResponse> getAllTransportServices() {
        List<TransportService> services = transportServiceRepository.findAll();
        return transportServiceMapper.toResponseList(services);
    }
}
