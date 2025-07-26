package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.reponse.TransportPackageResponse;
import com.bxt.quickrent_management_be.dto.request.TransportPackageRequest;
import com.bxt.quickrent_management_be.entities.TransportPackage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransportPackageMapper {
    TransportPackage toEntity(TransportPackageRequest transportPackageRequest);

    TransportPackageResponse toResponse(TransportPackage transportPackage);

    void updateTransportPackageFromDto(TransportPackage existingTransportPackage, TransportPackageRequest transportPackageRequest);

    List<TransportPackageResponse> toResponseList(List<TransportPackage> transportPackages);
}
