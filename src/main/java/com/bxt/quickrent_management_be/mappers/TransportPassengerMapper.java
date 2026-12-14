package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.request.TransportPassengerRequest;
import com.bxt.quickrent_management_be.dto.response.TransportPassengerResponse;
import com.bxt.quickrent_management_be.entities.TransportPassenger;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransportPassengerMapper {

    @Mapping(target = "transportService", ignore = true)
    @Mapping(target = "user", ignore = true)
    TransportPassenger toEntity(TransportPassengerRequest transportPassenger);

    @Mapping(target = "transportServiceId", source = "transportService.id")
    @Mapping(target = "userId", source = "user.id")
    TransportPassengerResponse toResponse(TransportPassenger save);

    List<TransportPassengerResponse> toResponseList(List<TransportPassenger> passengers);
}
