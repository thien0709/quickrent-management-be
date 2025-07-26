package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.repositories.TransportPackageRepository;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

public interface TransportPackageService {
    TransportPackageResponse createTransportPackage(TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackage(Long id , TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackageStatus(Long id, String status);
    void deleteTransportPackage(Long id);
    List<TransportPackageResponse> getAllTransportPackages();
    TransportPackageResponse getTransportPackageById(Long id);

}
