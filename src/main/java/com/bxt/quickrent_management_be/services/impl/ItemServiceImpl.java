package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.mappers.ItemMapper;
import com.bxt.quickrent_management_be.repositories.*;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.awt.*;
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

    @Override
    public ItemResponse addItem(ItemRequest itemRequest) {
        if (itemRequest == null) {
            return null;
        }

        User owner = userRepository.findById(itemRequest.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        Category category = categoryRepository.findById(itemRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Map từ request → entity
        Item newItem = itemMapper.toEntity(itemRequest);
        newItem.setOwner(owner);
        newItem.setCategory(category);
        newItem.setIsActive(true);
        newItem.setCreatedAt(Instant.now());

        // ✅ Lưu lần đầu để có ID cho quan hệ ảnh
        itemRepository.save(newItem);

        // ✅ Nếu có ảnh, upload và set ảnh chính
        if (itemRequest.getImages() != null && itemRequest.getImages().length > 0) {
            // Giả sử uploadImages trả về URL ảnh đầu tiên
            String primaryImageUrl = itemImageService.uploadImages(
                    Arrays.asList(itemRequest.getImages()), newItem
            );

            newItem.setImagePrimary(primaryImageUrl);


            itemRepository.save(newItem);
        }

        // ✅ Trả về DTO từ entity đã cập nhật
        return itemMapper.toResponse(newItem);
    }


    @Override
    public ItemResponse editItem(Long id, ItemRequest item) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));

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
    public boolean deleteItem(Long id) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));
        itemRepository.delete(existingItem);
        return true;
    }

    @Override
    public ItemResponse getItemById(Long id) {
        Item item = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));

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
            ItemResponse response = new ItemResponse();
            response.setId(item.getId());
            response.setTitle(item.getTitle());
            response.setDescription(item.getDescription());
            response.setDepositAmount(item.getDepositAmount());
            response.setConditionStatus(item.getConditionStatus());
            response.setAvailabilityStatus(item.getAvailabilityStatus());
            response.setIsActive(item.getIsActive());

            if (item.getOwner() != null) {
                response.setOwnerId(item.getOwner().getId());
            }

            if (item.getCategory() != null) {
                response.setCategoryId(item.getCategory().getId());
            }

            return response;
        });
    }

    @Override
    public Page<ItemResponse> getAvailableItems(int page, int size){
        Pageable pageable = PageRequest.of(page, size, Sort.by("id").descending());
        Page<Item> itemPage = itemRepository.findByAvailabilityStatus("AVAILABLE", pageable);

        return itemPage.map(item -> {
            ItemResponse response = new ItemResponse();
            response.setId(item.getId());
            response.setTitle(item.getTitle());
            response.setDescription(item.getDescription());
            response.setDepositAmount(item.getDepositAmount());
            response.setConditionStatus(item.getConditionStatus());
            response.setAvailabilityStatus(item.getAvailabilityStatus());
            response.setIsActive(item.getIsActive());

            if (item.getOwner() != null) {
                response.setOwnerId(item.getOwner().getId());
            }

            if (item.getCategory() != null) {
                response.setCategoryId(item.getCategory().getId());
            }

            return response;
        });
    }
}
