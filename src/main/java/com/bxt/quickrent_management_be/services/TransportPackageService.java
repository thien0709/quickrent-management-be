package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransportPackageService {
    TransportPackageResponse createTransportPackage(TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest transportPackageRequest);
    TransportPackageResponse updateTransportPackage(Long id, TransportPackageRequest transportPackageRequest, JwtPrincipal principal);
    TransportServiceResponse updateTransportPackageStatus(Long id, TransportStatus status);
    void deleteTransportPackage(Long id);
    void deleteTransportPackage(Long id, JwtPrincipal principal);
    List<TransportPackageResponse> getAllTransportPackages();
    PageResponse<TransportPackageResponse> getTransportPackagesPage(int page, int size);
    TransportPackageResponse getTransportPackageById(Long id);
    TransportPackageResponse getTransportPackageById(Long id, JwtPrincipal principal);

    Page<TransportPackageResponse> getPackagesBySender(Long senderId, int page, int defaultPageSize);
    Page<TransportPackageResponse> getPackagesByReceiver(Long receiverId, int page, int defaultPageSize);

    TransportPackageResponse requestDelivery(TransportPackageRequest request);
    void cancelDeliveryRequest(Long packageId, Long userId);
}
