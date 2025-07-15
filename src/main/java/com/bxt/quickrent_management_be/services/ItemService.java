package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ItemService {
    List<Item> findByName(String name);
    List<Item> findByCategory(String category);
    List<Item> findByPriceRange(Double minPrice, Double maxPrice);
    List<Item> findByLocation(String location);
    List<Item> findByAvailability(Boolean isAvailable);
    List<Item> findByRating(Double minRating, Double maxRating);
    List<Item> findByTags(List<String> tags);
    List<Item> findByUserId(Long userId);
    boolean addItem(ItemRequest item);
    boolean editItem(Long id, ItemRequest item);
    boolean deleteItem(Long id);

}
