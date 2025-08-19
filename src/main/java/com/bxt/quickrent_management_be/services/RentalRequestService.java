package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;

import java.util.List;

public interface RentalRequestService {
    RentalRequestResponse createRentalRequest(RentalRequestRequest request, Long userId);
    RentalRequestResponse getRentalRequestById(Long id);
    RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest rentalRequest);
    public RentalRequestResponse updateRentalRequestStatus(Long id, String status);
    void deleteRentalRequest(Long id);
    List<RentalRequestResponse> getRentalRequestByUser(Long id);
}
