package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.*;
import com.bxt.quickrent_management_be.services.ItemImageService;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;

@Service
@Transactional
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private ItemImageService itemImageService;

    @Override
    public boolean addItem(ItemRequest itemRequest) {
        if (itemRequest == null) {
            return false;
        }

        // Tìm owner từ userId
        User owner = userRepository.findById(itemRequest.getOwnerId())
                .orElseThrow(() -> new RuntimeException("Owner not found"));

        // Tìm category từ categoryId
        Category category = categoryRepository.findById(itemRequest.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found"));

        System.out.println("ItemRequest: " + itemRequest.getIsActive());
        // Tạo mới item
        Item newItem = new Item();
        newItem.setOwner(owner);
        newItem.setCategory(category);
        newItem.setTitle(itemRequest.getTitle());
        newItem.setDescription(itemRequest.getDescription());
        newItem.setDepositAmount(itemRequest.getDepositAmount());
        newItem.setConditionStatus(itemRequest.getConditionStatus());
        newItem.setAvailabilityStatus(itemRequest.getAvailabilityStatus());
        newItem.setIsActive(itemRequest.getIsActive());
        newItem.setCreatedAt(Instant.now());
        newItem.setUpdatedAt(Instant.now());
        newItem.setRentalPricePerHour(itemRequest.getRentalPricePerHour());


        Item item = itemRepository.save(newItem);
        if (itemRequest.getImages() != null) {
            itemImageService.uploadImages(Arrays.asList(itemRequest.getImages()), item);
        }



        return true;
    }


    @Override
    public boolean editItem(Long id, ItemRequest item) {
        Item existingItem = itemRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        // Cập nhật từng trường nếu có trong request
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
        return true;
    }

    @Override
    public boolean deleteItem(Long id) {
        return false;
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
            response.setActive(item.getIsActive());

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
