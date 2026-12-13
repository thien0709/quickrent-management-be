package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import org.springframework.data.domain.Page;

import java.util.List;

public interface TransportServiceService {
    TransportServiceResponse getTransportServiceById(Long id);
    TransportServiceResponse createTransportService(TransportServiceRequest transportService);
    TransportServiceResponse updateTransportServiceStatus(Long id, TransportStatus status);
    TransportServiceResponse updateTransportService(Long id, TransportServiceRequest transportService);
    void deleteTransportService(Long id);
    List<TransportServiceResponse> getAllTransportServices();

    // Workflow methods
    TransportServiceResponse confirmTrip(Long serviceId, Long driverId);
    TransportServiceResponse startTrip(Long serviceId, Long driverId);
    TransportServiceResponse completeTrip(Long serviceId, Long driverId);
    TransportServiceResponse cancelTrip(Long serviceId, Long driverId, String reason);
    boolean hasAnyBookings(Long serviceId);


    List<TransportPackageResponse> getPackagesByServiceId(Long id);

    List<TransportPassengerResponse> getPassengersByServiceId(Long id);
}