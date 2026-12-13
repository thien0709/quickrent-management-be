package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.TransactionImageResponse;
import com.bxt.quickrent_management_be.dto.request.TransactionImageRequest;
import com.bxt.quickrent_management_be.entities.TransactionsImage;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface TransactionImageMapper {

    @Mapping(target = "transactionId", source = "transaction.id")
    TransactionImageResponse toResponse(TransactionsImage entity);

    List<TransactionImageResponse> toResponseList(List<TransactionsImage> entities);

}
