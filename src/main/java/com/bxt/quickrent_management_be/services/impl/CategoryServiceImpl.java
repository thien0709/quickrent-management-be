package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.CategoryMapper;
import com.bxt.quickrent_management_be.repositories.CategoryRepository;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.services.CategoryService;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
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
    @Autowired
    private ItemRepository itemRepository;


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

        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
            String newImageUrl = this.cloudinaryService.uploadFile(request.getImageUrl());
            category.setImageUrl(newImageUrl);
        }

        categoryRepository.save(category);
        return category;
    }
    @Override
    public boolean deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));

        try {
            categoryRepository.delete(category);
            return true;
        } catch (DataIntegrityViolationException e) {
            if (e.getMessage().contains("foreign key constraint")) {
                throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION,
                        "Không thể xóa danh mục vì còn có sản phẩm thuộc danh mục này. Vui lòng xóa hoặc chuyển các sản phẩm sang danh mục khác trước.");
            }
            throw new BusinessException(ErrorCode.DATABASE_ERROR, "Lỗi cơ sở dữ liệu");
        }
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
