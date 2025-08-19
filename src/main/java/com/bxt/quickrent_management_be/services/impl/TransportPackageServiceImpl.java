package com.bxt.quickrent_management_be.services.impl;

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

import java.util.List;

@Service
@Transactional
public class TransportPackageServiceImpl implements TransportPackageService {
    @Autowired
    private TransportPackageRepository transportPackageRepository;
    @Autowired
    private TransportPackageMapper transportPackageMapper;

    @Autowired
    private TransportServiceMapper transportServiceMapper;

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TransportServiceRepository transportServiceRepository;
    @Override
    public TransportPackageResponse createTransportPackage(TransportPackageRequest transportPackageRequest) {
        User sender = userRepository.findById(transportPackageRequest.getSenderId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + transportPackageRequest.getSenderId()));
        User receiver = userRepository.findById(transportPackageRequest.getReceiptId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "User not found with id: " + transportPackageRequest.getReceiptId()));
        TransportService service = transportServiceRepository.findById(transportPackageRequest.getTransportServiceId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport service not found with id: " + transportPackageRequest.getTransportServiceId()));
        TransportPackage response = transportPackageMapper.toEntity(transportPackageRequest);
        response.setSender(sender);
        response.setReceipt(receiver);
        response.setTransportService(service);
        response = transportPackageRepository.save(response);
        return transportPackageMapper.toResponse(response);
    }

    @Override
    public TransportPackageResponse updateTransportPackage(Long id , TransportPackageRequest transportPackageRequest) {
        TransportPackage existingTransportPackage = transportPackageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND , "Transport package not found with id: " + id));
        if(transportPackageRequest.getFromLatitude() !=null){
            existingTransportPackage.setFromLatitude(transportPackageRequest.getFromLatitude());
        }
        if(transportPackageRequest.getFromLongitude() !=null){
            existingTransportPackage.setFromLongitude(transportPackageRequest.getFromLongitude());
        }
        if(transportPackageRequest.getToLatitude() !=null){
            existingTransportPackage.setToLatitude(transportPackageRequest.getToLatitude());
        }
        if(transportPackageRequest.getToLongitude() !=null){
            existingTransportPackage.setToLongitude(transportPackageRequest.getToLongitude());
        }
        if(transportPackageRequest.getPackageDescription() !=null){
            existingTransportPackage.setPackageDescription(transportPackageRequest.getPackageDescription());
        }
        if(transportPackageRequest.getPackageWeight() !=null){
            existingTransportPackage.setPackageWeight(transportPackageRequest.getPackageWeight());
        }
        existingTransportPackage = transportPackageRepository.save(existingTransportPackage);
        return transportPackageMapper.toResponse(existingTransportPackage);
    }

    @Override
    public TransportServiceResponse updateTransportPackageStatus(Long id, String status) {
        TransportPackage transportPackage = transportPackageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport package not found with id: " + id));
        TransportService transportService = transportPackage.getTransportService();
        transportService.setStatus(status);
        transportServiceRepository.save(transportService);
        return transportServiceMapper.toResponse(transportService);
    }

    @Override
    public void deleteTransportPackage(Long id) {
        TransportPackage transportPackage = transportPackageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport package not found with id: " + id));
        transportPackageRepository.delete(transportPackage);

    }

    @Override
    public List<TransportPackageResponse> getAllTransportPackages() {
        List<TransportPackage> transportPackages = transportPackageRepository.findAll();
        return transportPackageMapper.toResponseList(transportPackages);
    }

    @Override
    public TransportPackageResponse getTransportPackageById(Long id) {
        TransportPackage transportPackage = transportPackageRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Transport package not found with id: " + id));
        return transportPackageMapper.toResponse(transportPackage);
    }
}
