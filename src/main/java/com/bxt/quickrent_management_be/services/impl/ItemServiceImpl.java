package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.User;
import com.bxt.quickrent_management_be.repositories.CategoryRepository;
import com.bxt.quickrent_management_be.repositories.ItemRepository;
import com.bxt.quickrent_management_be.repositories.UserRepository;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {

    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;


    @Override
    public List<Item> findByName(String name) {
        return List.of();
    }

    @Override
    public List<Item> findByCategory(String category) {
        return List.of();
    }

    @Override
    public List<Item> findByPriceRange(Double minPrice, Double maxPrice) {
        return List.of();
    }

    @Override
    public List<Item> findByLocation(String location) {
        return List.of();
    }

    @Override
    public List<Item> findByAvailability(Boolean isAvailable) {
        return List.of();
    }

    @Override
    public List<Item> findByRating(Double minRating, Double maxRating) {
        return List.of();
    }

    @Override
    public List<Item> findByTags(List<String> tags) {
        return List.of();
    }

    @Override
    public List<Item> findByUserId(Long userId) {
        return List.of();
    }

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

        // Tạo mới item
        Item newItem = new Item();
        newItem.setOwner(owner);
        newItem.setCategory(category);
        newItem.setTitle(itemRequest.getTitle());
        newItem.setDescription(itemRequest.getDescription());
        newItem.setDepositAmount(itemRequest.getDepositAmount());
        newItem.setConditionStatus(itemRequest.getConditionStatus());
        newItem.setAvailabilityStatus(itemRequest.getAvailabilityStatus());
        newItem.setActive(itemRequest.getActive());
        newItem.setCreatedAt(Instant.now());
        newItem.setUpdatedAt(Instant.now());

        itemRepository.save(newItem);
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
        if (item.getActive() != null) {
            existingItem.setActive(item.getActive());
        }

        existingItem.setUpdatedAt(Instant.now());

        itemRepository.save(existingItem);
        return true;
    }

    @Override
    public boolean deleteItem(Long id) {
        return false;
    }
}
