package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.reponse.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.entities.TransportPassenger;

public interface TransportPassengerService {
    TransportPassengerResponse createTransportPassenger(TransportPassengerRequest transportPassenger);
    TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest transportPassenger);
    TransportServiceResponse updateTransportPassengerStatus(Long id, String status) ;
    TransportPassengerResponse getTransportPassengerById(Long id);
    void deleteTransportPassenger(Long id);

}
