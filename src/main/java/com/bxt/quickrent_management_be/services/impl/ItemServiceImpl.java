package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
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
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ItemImageService itemImageService;
    @Autowired
    private ItemMapper itemMapper;

//    @Override
//    public ItemResponse addItem(ItemRequest itemRequest) {
//        if (itemRequest == null) {
//            return null;
//        }
//
//        User owner = userRepository.findById(itemRequest.getOwnerId())
//                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Owner not found"));
//
//        Category category = categoryRepository.findById(itemRequest.getCategoryId())
//                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));
//
//        Item newItem = itemMapper.toEntity(itemRequest);
//        newItem.setOwner(owner);
//        newItem.setCategory(category);
//        newItem.setIsActive(true);
//        newItem.setCreatedAt(Instant.now());
//
//        itemRepository.save(newItem);
//
//        if (itemRequest.getImages() != null && itemRequest.getImages().length > 0) {
//            String primaryImageUrl = itemImageService.uploadImages(
//                    Arrays.asList(itemRequest.getImages()), newItem
//            );
//
//            newItem.setImagePrimary(primaryImageUrl);
//            itemRepository.save(newItem);
//        }
//
//        return itemMapper.toResponse(newItem);
//    }

    @Override
    public ItemResponse addItem(ItemRequest req, List<MultipartFile> images) {
        User owner = userRepository.findById(req.getOwnerId())
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND, "Owner not found"));
        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));

        Item newItem = itemMapper.toEntity(req);
        newItem.setOwner(owner);
        newItem.setCategory(category);
        newItem.setIsActive(Boolean.TRUE.equals(req.getIsActive()));
        newItem.setCreatedAt(Instant.now());
        itemRepository.save(newItem);

        if (images != null && !images.isEmpty()) {
            String primaryImageUrl = itemImageService.uploadImages(images, newItem);
            newItem.setImagePrimary(primaryImageUrl);
            itemRepository.save(newItem);
        }
        return itemMapper.toResponse(newItem);
    }

    @Override
    public ItemResponse editItem(Long id, ItemRequest item) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));

        if (item.getTitle() != null && !item.getTitle().isBlank()) {
            existingItem.setTitle(item.getTitle());
        }
        if (item.getDescription() != null && !item.getDescription().isBlank()) {
            existingItem.setDescription(item.getDescription());
        }
        if (item.getDepositAmount() != null) {
            existingItem.setDepositAmount(item.getDepositAmount());
        }
        if (item.getConditionStatus() != null && !item.getConditionStatus().isBlank()) {
            existingItem.setConditionStatus(item.getConditionStatus());
        }
        if (item.getAvailabilityStatus() != null && !item.getAvailabilityStatus().isBlank()) {
            existingItem.setAvailabilityStatus(item.getAvailabilityStatus());
        }
        if (item.getIsActive() != null) {
            existingItem.setIsActive(item.getIsActive());
        }

        existingItem.setUpdatedAt(Instant.now());

        itemRepository.save(existingItem);
        return itemMapper.toResponse(existingItem);
    }

    @Override
    public void deleteItem(Long id) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));
        itemRepository.delete(existingItem);
    }

    @Override
    public ItemResponse getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Item not found"));

        ItemResponse response = itemMapper.toResponse(item);

        if (item.getOwner() != null) {
            response.setOwnerId(item.getOwner().getId());
        }

        if (item.getCategory() != null) {
            response.setCategoryId(item.getCategory().getId());
        }

        return response;
    }

    @Override
    public Page<ItemResponse> searchItems(ItemRequest request, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Item> itemPage = itemRepository.findAll(ItemSpecification.filterByRequest(request), pageable);

        return itemPage.map(item -> {
            ItemResponse response = itemMapper.toResponse(item);
            response.setImagePrimary(item.getImagePrimary());
            return response;
        });
    }


    @Override
    public Page<ItemResponse> getAvailableItems(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Item> itemPage = itemRepository.findByAvailabilityStatus("AVAILABLE", pageable);

        return itemPage.map(item -> itemMapper.toResponse(item));
    }

    @Override
    public Page<ItemResponse> getItemsByCategory(Long categoryId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Category not found"));

        Page<Item> itemPage = itemRepository.findByCategory(category, pageable);

        return itemPage.map(item -> itemMapper.toResponse(item));
    }
}
