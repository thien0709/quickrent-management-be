package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.reponse.RentalPricingResponse;
import com.bxt.quickrent_management_be.dto.request.RentalPricingRequest;
import com.bxt.quickrent_management_be.entities.RentalPricing;
import org.mapstruct.Mapper;
import java.util.List;

@Mapper(componentModel = "spring")
public interface RentalPricingMapper {

    RentalPricing toEntity(RentalPricingRequest request);

    RentalPricingResponse toResponse(RentalPricing entity);

    List<RentalPricingResponse> toResponseList(List<RentalPricing> entities);
}