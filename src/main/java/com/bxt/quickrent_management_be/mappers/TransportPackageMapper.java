package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface TransportPackageMapper {

    @Mapping(target = "sender", ignore = true)
    @Mapping(target = "receipt", ignore = true)
    @Mapping(target = "transportService", ignore = true)
    @Mapping(target = "rentalRequest", ignore = true)
    TransportPackage toEntity(TransportPackageRequest transportPackageRequest);

    @Mapping(target = "senderId", source = "sender.id")
    @Mapping(target = "receiptId", source = "receipt.id")
    @Mapping(target = "transportServiceId", source = "transportService.id")
    @Mapping(target = "rentalRequestId", source = "rentalRequest.id")
    TransportPackageResponse toResponse(TransportPackage transportPackage);

    List<TransportPackageResponse> toResponseList(List<TransportPackage> transportPackages);
}
