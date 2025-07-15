package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.RentalPricingResponse;
import com.bxt.quickrent_management_be.dto.request.RentalPricingRequest;

import java.util.List;

public interface RentalPricingService {
    List<RentalPricingResponse> getAllRentalPricing(Long itemId);
    RentalPricingResponse getRentalPricingById(Long id);
    boolean addRentalPricing(RentalPricingRequest rentalPricingRequest);
    boolean updateRentalPricing(Long id, RentalPricingRequest rentalPricingRequest);
    boolean deleteRentalPricing(Long id);

}
