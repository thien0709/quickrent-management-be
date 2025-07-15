package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.RentalPricingResponse;
import com.bxt.quickrent_management_be.dto.request.RentalPricingRequest;
import com.bxt.quickrent_management_be.entities.RentalPricing;
import com.bxt.quickrent_management_be.mappers.RentalPricingMapper;
import com.bxt.quickrent_management_be.repositories.RentalPricingRepository;
import com.bxt.quickrent_management_be.services.RentalPricingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RentalPricingServiceImpl implements RentalPricingService {
    @Autowired
    private RentalPricingRepository rentalPricingRepository;

    @Autowired
    private RentalPricingMapper rentalPricingMapper;


    @Override
    public List<RentalPricingResponse> getAllRentalPricing(Long itemId) {

        List<RentalPricing> pricings = rentalPricingRepository.findAllByItemId(itemId);
        return rentalPricingMapper.toResponseList(pricings);
    }

    @Override
    public RentalPricingResponse getRentalPricingById(Long id) {
        RentalPricing pricing = rentalPricingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental pricing not found with id: " + id));
        return rentalPricingMapper.toResponse(pricing);
    }

    @Override
    public boolean addRentalPricing(RentalPricingRequest rentalPricingRequest) {
        RentalPricing rentalPricing = rentalPricingMapper.toEntity(rentalPricingRequest);
        rentalPricingRepository.save(rentalPricing);
        return true;
    }

    @Override
    public boolean updateRentalPricing(Long id, RentalPricingRequest rentalPricingRequest) {
        RentalPricing existingPricing = rentalPricingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Rental pricing not found with id: " + id));

        // Cập nhật từng trường
        existingPricing.setRentalUnit(rentalPricingRequest.getRentalUnit());
        existingPricing.setPricePerUnit(rentalPricingRequest.getPricePerUnit());

        rentalPricingRepository.save(existingPricing);
        return true;
    }

    @Override
    public boolean deleteRentalPricing(Long id) {
        if (!rentalPricingRepository.existsById(id)) {
            return false;
        }

        rentalPricingRepository.deleteById(id);
        return true;
    }

}
