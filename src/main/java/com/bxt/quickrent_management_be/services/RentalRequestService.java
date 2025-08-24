package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import org.springframework.data.domain.Page;

import java.util.List;

public interface RentalRequestService {
    RentalRequestResponse createRentalRequest(RentalRequestRequest request, Long userId);
    RentalRequestResponse getRentalRequestById(Long id);
    RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest rentalRequest);
    RentalRequestResponse updateRentalRequestStatus(Long id, String newStatus, JwtPrincipal principal);
    void deleteRentalRequest(Long id);
    Page<RentalRequestResponse> getRentalRequestByUser(Long id, int page, int size);
    Page<RentalRequestResponse> getRentalRequestByRenterUser(Long renterId, int page, int size);
}
