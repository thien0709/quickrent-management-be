package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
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

    Page<TransportServiceResponse> getServicesByDriver(Long driverId, int page, int size);
    Page<TransportServiceResponse> getServicesByParticipant(Long userId, int page, int size);

    Page<TransportServiceResponse> getServicesBySender(Long senderId, int page, int size);
    Page<TransportServiceResponse> getServicesByReceiver(Long receiverId, int page, int size);
    Page<TransportServiceResponse> getServicesAsPassenger(Long userId, int page, int size);
}