package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransportPackageService {
    TransportPackageResponse createTransportPackage(TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest transportPackageRequest);
    TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status);
    void deleteTransportPackage(Long id);
    List<TransportPackageResponse> getAllTransportPackages();
    TransportPackageResponse getTransportPackageById(Long id);


    Page<TransportPackageResponse> getPackagesBySender(Long aLong, int page, int defaultPageSize);
    Page<TransportPackageResponse> getPackagesByReceiver(Long aLong, int page, int defaultPageSize);

    TransportPackageResponse requestDelivery(TransportPackageRequest request);
    void cancelDeliveryRequest(Long packageId, Long userId);
}