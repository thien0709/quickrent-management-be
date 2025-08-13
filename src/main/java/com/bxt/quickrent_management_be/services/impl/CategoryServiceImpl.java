package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.CategoryMapper;
import com.bxt.quickrent_management_be.repositories.CategoryRepository;
import com.bxt.quickrent_management_be.services.CategoryService;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private CategoryMapper categoryMapper;


    @Override
    public Category addCategory(CategoryRequest request) {
        Category category = categoryMapper.toEntity(request);
        category.setImageUrl(this.cloudinaryService.uploadFile(request.getImageUrl()));
        categoryRepository.save(category);
        return category;

    }

    @Override
    public Category updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));

        if (request.getName() != null && !request.getName().isBlank()) {
            category.setName(request.getName());
        }

        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            category.setDescription(request.getDescription());
        }

        categoryRepository.save(category);
        return category;
    }

    @Override
    public boolean deleteCategory(Long id) {
        Category category = categoryRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));
        categoryRepository.delete(category);
        return  true;
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));
    }
}
