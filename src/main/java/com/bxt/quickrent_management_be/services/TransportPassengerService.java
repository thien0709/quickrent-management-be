package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import org.springframework.data.domain.Page;

public interface TransportPassengerService {
    TransportPassengerResponse createTransportPassenger(TransportPassengerRequest transportPassenger);
    TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest transportPassenger);
    TransportPassengerResponse updateTransportPassenger(Long id, TransportPassengerRequest transportPassenger, JwtPrincipal principal);
    TransportServiceResponse updateTransportPassengerStatus(Long id, TransportStatus status);
    TransportPassengerResponse getTransportPassengerById(Long id);
    TransportPassengerResponse getTransportPassengerById(Long id, JwtPrincipal principal);
    void deleteTransportPassenger(Long id);
    void deleteTransportPassenger(Long id, JwtPrincipal principal);

    Page<TransportPassengerResponse> getTransportPassengersOwner(Long userId, int page, int size);
    Page<TransportPassengerResponse> getTransportPassengersRental(Long userId, int page, int size);

    TransportPassengerResponse bookRide(TransportPassengerRequest request);
    void cancelBooking(Long passengerId, Long userId);
}
