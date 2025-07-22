package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.reponse.RentalRequestResponse;
import com.bxt.quickrent_management_be.dto.request.RentalRequestRequest;
import com.bxt.quickrent_management_be.entities.RentalRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface RentalRequestMapper {

    // Chuyển từ DTO -> Entity
    RentalRequest toEntity(RentalRequestRequest dto);

    // Chuyển từ Entity -> Response
    RentalRequestResponse toResponse(RentalRequest entity);
}