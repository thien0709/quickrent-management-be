package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingMapper {

    @Mapping(target = "rater", ignore = true)
    @Mapping(target = "ratedUser" , ignore = true)
    Rating toEntity(RatingRequest request);
}
