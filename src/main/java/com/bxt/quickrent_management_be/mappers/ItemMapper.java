package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.data.domain.Page;

@Mapper(componentModel =  "spring")
public interface ItemMapper {

    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "imagePrimary", ignore = true)
    Item toEntity(ItemRequest itemRequest);


    @Mapping(target = "ownerId", source = "owner.id")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "lat" )
    ItemResponse toResponse(Item item);


    PageResponse<ItemResponse> toPageResponse(Page<ItemResponse> page);
}
