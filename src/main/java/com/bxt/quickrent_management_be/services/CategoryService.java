package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface CategoryService {

    Category addCategory(CategoryRequest request);

    Category updateCategory(Long id, CategoryRequest request);

    boolean deleteCategory(Long id);

    List<Category> getAllCategories();

    Category getCategoryById(Long id);
}
