package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.request.RatingRequest;
import com.bxt.quickrent_management_be.dto.response.RatingResponse;
import com.bxt.quickrent_management_be.entities.Rating;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RatingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rater", ignore = true)
    @Mapping(target = "ratedUser", ignore = true)
    @Mapping(target = "item", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Rating toEntity(RatingRequest request);

    @Mapping(target = "raterId", source = "rater.id")
    @Mapping(target = "ratedUserId", source = "ratedUser.id")
    @Mapping(target = "itemId", source = "item.id")
    RatingResponse toResponse(Rating save);

    List<RatingResponse> toResponseList(List<Rating> ratings);
}
