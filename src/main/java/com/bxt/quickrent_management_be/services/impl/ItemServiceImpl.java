package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.ItemCondition;
import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.mappers.ItemMapper;
import com.bxt.quickrent_management_be.repositories.*;
import com.bxt.quickrent_management_be.services.ItemImageService;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired private ItemRepository itemRepository;
    @Autowired private UserRepository userRepository;
    @Autowired private CategoryRepository categoryRepository;
    @Autowired private ItemImageService itemImageService;
    @Autowired private ItemMapper itemMapper;

    @Override
    public ItemResponse addItem(ItemRequest req, List<MultipartFile> images, Long userId) {
        User owner = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Owner not found"));
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));

        Item newItem = itemMapper.toEntity(req);
        newItem.setOwner(owner);
        newItem.setCategory(category);
        newItem.setIsActive(req.getIsActive() != null ? req.getIsActive() : true);
        newItem.setCreatedAt(Instant.now());
        newItem.setLat(owner.getLatitude());
        newItem.setLng(owner.getLongitude());

        // Cập nhật để gán Enum một cách an toàn
        if (StringUtils.hasText(req.getConditionStatus())) {
            newItem.setConditionStatus(ItemCondition.valueOf(req.getConditionStatus().toUpperCase()));
        }
        if (StringUtils.hasText(req.getAvailabilityStatus())) {
            newItem.setAvailabilityStatus(ItemAvailability.valueOf(req.getAvailabilityStatus().toUpperCase()));
        }

        // Lưu item trước để có ID cho việc upload ảnh
        itemRepository.save(newItem);

        if (images != null && !images.isEmpty()) {
            String primaryImageUrl = itemImageService.uploadImages(images, newItem);
            newItem.setImagePrimary(primaryImageUrl);
            itemRepository.save(newItem); // Cập nhật lại item với ảnh chính
        }

        return itemMapper.toResponse(newItem);
    }

    @Override
    public ItemResponse editItem(Long id, ItemRequest itemRequest, Long currentUserId) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));
        if (!existingItem.getOwner().getId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền chỉnh sửa sản phẩm này");
        }
        return editItem(id, itemRequest);
    }

    @Override
    public ItemResponse editItem(Long id, ItemRequest itemRequest) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));

        if (StringUtils.hasText(itemRequest.getTitle())) {
            existingItem.setTitle(itemRequest.getTitle());
        }
        if (StringUtils.hasText(itemRequest.getDescription())) {
            existingItem.setDescription(itemRequest.getDescription());
        }
        if (itemRequest.getDepositAmount() != null) {
            existingItem.setDepositAmount(itemRequest.getDepositAmount());
        }
        if (itemRequest.getIsActive() != null) {
            existingItem.setIsActive(itemRequest.getIsActive());
        }

        if (StringUtils.hasText(itemRequest.getConditionStatus())) {
            existingItem.setConditionStatus(ItemCondition.valueOf(itemRequest.getConditionStatus().toUpperCase()));
        }
        if (StringUtils.hasText(itemRequest.getAvailabilityStatus())) {
            existingItem.setAvailabilityStatus(ItemAvailability.valueOf(itemRequest.getAvailabilityStatus().toUpperCase()));
        }

        existingItem.setUpdatedAt(Instant.now());

        return itemMapper.toResponse(itemRepository.save(existingItem));
    }

    @Override
    public void deleteItem(Long id, Long currentUserId) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));
        if (!existingItem.getOwner().getId().equals(currentUserId)) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_PERMISSIONS, "Bạn không có quyền xóa sản phẩm này");
        }
        itemRepository.delete(existingItem);
    }

    @Override
    public void deleteItem(Long id) {
        if (!itemRepository.existsById(id)) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found");
        }
        itemRepository.deleteById(id);
    }

    @Override
    public ItemResponse getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));
        return itemMapper.toResponse(item);
    }

    @Override
    public Page<ItemResponse> searchItems(ItemRequest request, int page, int size, Double centerLat, Double centerLng, Double radiusKm) {
        Pageable pageable = PageRequest.of(page, size);
        Specification<Item> spec = Specification.allOf(
                ItemSpecification.filterByRequest(request),
                ItemSpecification.withinBoundingBox(centerLat, centerLng, radiusKm)
        );
        Page<Item> items = itemRepository.findAll(spec, pageable);
        return items.map(itemMapper::toResponse);
    }

    @Override
    public Page<ItemResponse> getAvailableItems(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        // SỬA LỖI Ở ĐÂY: Truyền vào Enum thay vì String
        Page<Item> itemPage = itemRepository.findByAvailabilityStatus(ItemAvailability.AVAILABLE, pageable);
        return itemPage.map(itemMapper::toResponse);
    }

    @Override
    public Page<ItemResponse> getItemsByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));
        Page<Item> itemPage = itemRepository.findByCategory(category, pageable);
        return itemPage.map(itemMapper::toResponse);
    }
}