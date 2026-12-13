package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.entities.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface RatingMapper {

    @Mapping(target = "rater", ignore = true)
    @Mapping(target = "ratedUser" , ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Rating toEntity(RatingRequest request);

    @Mapping(target = "raterId", source = "rater.id")
    @Mapping(target = "ratedUserId", source = "ratedUser.id")
    RatingResponse toResponse(Rating save);
}
