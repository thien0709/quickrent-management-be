package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.RentalTransactionResponse;
import com.bxt.quickrent_management_be.dto.request.RentalTransactionRequest;
import com.bxt.quickrent_management_be.entities.RentalTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RentalTransactionMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "transactionCode", ignore = true)
    @Mapping(target = "amount", ignore = true)
    @Mapping(target =  "depositAmount", ignore = true)
    RentalTransaction toEntity(RentalTransactionRequest rentalTransactionRequest);

    @Mapping(source = "rentalRequest.id", target = "rentalRequestId")
    RentalTransactionResponse toResponse(RentalTransaction rentalTransaction);

    void updateRentalTransactionFromDto( @MappingTarget  RentalTransaction existingTransaction,RentalTransactionRequest rentalTransactionRequest);
}
