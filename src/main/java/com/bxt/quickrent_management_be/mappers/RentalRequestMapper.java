package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.dto.response.RentalRequestResponse;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(
        componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE
)
public interface RentalRequestMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "renter", ignore = true)
    @Mapping(target = "item", ignore = true)
    @Mapping(target = "paymentMethod", ignore = true)
    @Mapping(target = "latFrom", ignore = true)
    @Mapping(target = "lngFrom", ignore = true)
    RentalRequest toEntity(RentalRequestRequest requestDto);

    @Mapping(source = "item.id", target = "itemId")
    @Mapping(source = "renter.id", target = "renterId")
    RentalRequestResponse toResponse(RentalRequest savedRequest);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "totalPrice", ignore = true)
    @Mapping(target = "paymentMethod", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "renter", ignore = true)
    @Mapping(target = "item", ignore = true)
    @Mapping(target = "latFrom", ignore = true)
    @Mapping(target = "lngFrom", ignore = true)
    void updateRentalRequestFromDto(@MappingTarget RentalRequest existing, RentalRequestRequest requestDto);

    List<RentalRequestResponse> toResponseList(List<RentalRequest> rentalRequests);
}
