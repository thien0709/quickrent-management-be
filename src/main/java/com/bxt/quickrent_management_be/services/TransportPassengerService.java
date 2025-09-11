package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.reponse.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;

public interface TransportPassengerService {
    TransportPassengerResponse createTransportPassenger(TransportPassengerRequest transportPassenger);
    TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest transportPassenger);
    TransportServiceResponse updateTransportPassengerStatus(Long id, TransportStatus status);
    TransportPassengerResponse getTransportPassengerById(Long id);
    void deleteTransportPassenger(Long id);
}