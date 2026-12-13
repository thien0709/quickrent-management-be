package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.TransportServiceResponse;
import com.bxt.quickrent_management_be.dto.request.TransportServiceRequest;
import com.bxt.quickrent_management_be.entities.TransportService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransportServiceMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "driver", ignore = true)
    TransportService toEntity(TransportServiceRequest transportService);

    @Mapping(target = "driverId" , source = "driver.id")
    TransportServiceResponse toResponse(TransportService transportService);

    List<TransportServiceResponse> toResponseList(List<TransportService> services);
}
