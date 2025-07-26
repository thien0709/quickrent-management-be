package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;

public interface RentalRequestService {
    RentalRequestResponse createRentalRequest(RentalRequestRequest request);
    RentalRequestResponse getRentalRequestById(Long id);
    RentalRequestResponse updateRentalRequest(Long id, RentalRequestRequest rentalRequest);
    public RentalRequestResponse updateRentalRequestStatus(Long id, String status);
    void deleteRentalRequest(Long id);
}
