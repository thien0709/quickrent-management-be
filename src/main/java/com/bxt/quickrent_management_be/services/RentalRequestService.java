package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RentalRequestService {
    RentalRequestResponse createRentalRequest(RentalRequestRequest request, Long userId);
    RentalRequestResponse getRentalRequestById(Long id);
    RentalRequestResponse getRentalRequestById(Long id, JwtPrincipal principal);
    RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest rentalRequest);
    RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest rentalRequest, JwtPrincipal principal);
    void deleteRentalRequest(Long id);
    void deleteRentalRequest(Long id, JwtPrincipal principal);
    Page<RentalRequestResponse> getRentalRequestByUser(Long id, int page, int size);
    Page<RentalRequestResponse> getRentalRequestByRenterUser(Long renterId, int page, int size);
    RentalRequestResponse confirmRentalRequest(Long id, JwtPrincipal principal);
    RentalRequestResponse rejectRentalRequest(Long id, JwtPrincipal principal);
    RentalRequestResponse cancelRentalRequest(Long id, JwtPrincipal principal);
    RentalRequestResponse completeRentalRequest(Long id, JwtPrincipal principal);
    RentalRequestResponse startRental(Long id, JwtPrincipal principal);
    List<RentalRequestResponse> getConfirmedRentalRequestsByRenter(Long userId);
    Page<RentalRequestResponse> getAllRentalRequests(int page, int size, String sort, String direction);
}
