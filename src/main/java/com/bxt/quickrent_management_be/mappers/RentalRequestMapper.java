package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RentalRequestMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "renter" ,ignore = true)
    @Mapping(target = "item", ignore = true)
    RentalRequest toEntity(RentalRequestRequest requestDto);

    RentalRequestResponse toResponse(RentalRequest savedRequest);
}
