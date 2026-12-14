package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.dto.response.CategoryResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.entities.Category;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CategoryService {

    Category addCategory(CategoryRequest request);

    CategoryResponse addCategoryResponse(CategoryRequest request);

    Category updateCategory(Long id, CategoryRequest request);

    CategoryResponse updateCategoryResponse(Long id, CategoryRequest request);

    boolean deleteCategory(Long id);

    List<Category> getAllCategories();

    Page<Category> getCategories(int page, int size);

    PageResponse<CategoryResponse> getCategoriesPage(int page, int size);

    Category getCategoryById(Long id);
}
