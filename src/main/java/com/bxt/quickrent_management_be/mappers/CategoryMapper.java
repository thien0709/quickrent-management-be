package com.bxt.quickrent_management_be.mappers;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    @Mapping(target = "imageUrl", ignore = true)
    Category toEntity(CategoryRequest request);
}
