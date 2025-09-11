package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;

import java.util.List;

public interface TransportPackageService {
    TransportPackageResponse createTransportPackage(TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest transportPackageRequest);
    TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status);
    void deleteTransportPackage(Long id);
    List<TransportPackageResponse> getAllTransportPackages();
    TransportPackageResponse getTransportPackageById(Long id);
}