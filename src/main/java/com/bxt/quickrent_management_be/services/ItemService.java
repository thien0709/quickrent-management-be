package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import org.springframework.data.domain.Page;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;


public interface ItemService {
    Page<ItemResponse> searchItems(
            ItemRequest request,
            int page,
            int size,
            Double centerLat,
            Double centerLng,
            Double radiusKm
    );
    ItemResponse addItem(ItemRequest req, List<MultipartFile> images, Long userId);
    ItemResponse editItem(Long id, ItemRequest item);
    void deleteItem(Long id);
    ItemResponse getItemById(Long id);
    Page<ItemResponse> getAvailableItems(int page, int size);
    Page<ItemResponse> getItemsByCategory(Long categoryId, int page, int size);
}
