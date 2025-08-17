package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import com.bxt.quickrent_management_be.entities.TransportService;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.TransportPackageMapper;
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

    @Autowired
    private TransportPassengerRepository transportPassengerRepository;
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TransportPassengerMapper transportPassengerMapper;
    @Autowired
    TransportServiceMapper transportServiceMapper;


    @Override
    public TransportPassengerResponse createTransportPassenger(TransportPassengerRequest transportPassenger) {
        TransportService transportService = transportServiceRepository.findById(transportPassenger.getTransportServiceId()).orElseThrow(() -> new RuntimeException("Transport service not found with id: " + transportPassenger.getTransportServiceId()));
        User user = userRepository.findById(transportPassenger.getUserId()).orElseThrow(() -> new RuntimeException("User not found with id: " + transportPassenger.getUserId()));
        TransportPassenger passenger = transportPassengerMapper.toEntity(transportPassenger);
        passenger.setTransportService(transportService);
        passenger.setUser(user);
        return transportPassengerMapper.toResponse(transportPassengerRepository.save(passenger));
    }

    @Override
    public TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest transportPassenger) {
        TransportPassenger existingPassenger = transportPassengerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport passenger not found with id: " + id));
        if (transportPassenger.getPickupLatitude() != null) {
            existingPassenger.setPickupLatitude(transportPassenger.getPickupLatitude());
        }
        if (transportPassenger.getPickupLongitude() != null) {
            existingPassenger.setPickupLongitude(transportPassenger.getPickupLongitude());
        }
        if (transportPassenger.getDropoffLatitude() != null) {
            existingPassenger.setDropoffLatitude(transportPassenger.getDropoffLatitude());
        }
        if (transportPassenger.getDropoffLongitude() != null) {
            existingPassenger.setDropoffLongitude(transportPassenger.getDropoffLongitude());
        }

        return transportPassengerMapper.toResponse(transportPassengerRepository.save(existingPassenger));
    }

    @Override
    public TransportServiceResponse updateTransportPassengerStatus(Long id, String status) {
        TransportPassenger transportPackage = transportPassengerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport package not found with id: " + id));
        TransportService transportService = transportPackage.getTransportService();
        transportService.setStatus(status);
        transportServiceRepository.save(transportService);

        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public TransportPassengerResponse getTransportPassengerById(Long id) {
        TransportPassenger passenger = transportPassengerRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport passenger not found with id: " + id));
        return transportPassengerMapper.toResponse(passenger);
    }

    @Override
    public void deleteTransportPassenger(Long id) {
        if (!transportPassengerRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport passenger not found with id: " + id);
        }
        transportPassengerRepository.deleteById(id);
    }
}
