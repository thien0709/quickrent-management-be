package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.ItemImageResponse;
import com.bxt.quickrent_management_be.entities.ItemImage;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ItemImageMapper {
    ItemImageResponse toResponse(ItemImage itemImage);
    List<ItemImageResponse> toResponseList(List<ItemImage> itemImages);
}
