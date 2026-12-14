package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.dto.request.CategoryRequest;
import com.bxt.quickrent_management_be.dto.response.CategoryResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.CategoryMapper;
import com.bxt.quickrent_management_be.repositories.CategoryRepository;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.services.CategoryService;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CloudinaryService cloudinaryService;
    private final CategoryMapper categoryMapper;
    private final ItemRepository itemRepository;

    @Override
    @Transactional
    public Category addCategory(CategoryRequest request) {
        Category category = categoryMapper.toEntity(request);
        if (request.getImageUrl() != null && !request.getImageUrl().isEmpty()) {
            category.setImageUrl(this.cloudinaryService.uploadFile(request.getImageUrl()));
        }
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public CategoryResponse addCategoryResponse(CategoryRequest request) {
        return categoryMapper.toResponse(addCategory(request));
    }

    @Override
    @Transactional
    public Category updateCategory(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found with id: " + id));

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

        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public CategoryResponse updateCategoryResponse(Long id, CategoryRequest request) {
        return categoryMapper.toResponse(updateCategory(id, request));
    }

    @Override
    @Transactional
    public boolean deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found with id: " + id));

        if (itemRepository.existsByCategoryIdAndDeletedAtIsNull(id)) {
            throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION,
                    "Không thể xóa danh mục vì còn có sản phẩm thuộc danh mục này. Vui lòng xóa hoặc chuyển các sản phẩm sang danh mục khác trước.");
        }

        try {
            categoryRepository.delete(category);
            categoryRepository.flush();
            return true;
        } catch (DataIntegrityViolationException e) {
            throw new BusinessException(ErrorCode.CONSTRAINT_VIOLATION,
                    "Không thể xóa danh mục vì còn dữ liệu liên quan.");
        }
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Override
    public Page<Category> getCategories(int page, int size) {
        return categoryRepository.findAll(
                PageRequest.of(PaginationUtils.sanitizePage(page), PaginationUtils.sanitizeSize(size), Sort.by("id").ascending())
        );
    }

    @Override
    public PageResponse<CategoryResponse> getCategoriesPage(int page, int size) {
        Page<CategoryResponse> result = getCategories(page, size).map(categoryMapper::toResponse);
        return PageResponse.from(result);
    }

    @Override
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.CATEGORY_NOT_FOUND, "Category not found with id: " + id));
    }
}
