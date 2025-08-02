package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import org.springframework.data.domain.Page;


public interface ItemService {
    Page<ItemResponse> searchItems(ItemRequest request, int page, int size);
    boolean addItem(ItemRequest item);
    boolean editItem(Long id, ItemRequest item);
    boolean deleteItem(Long id);
    ItemResponse getItemById(Long id);
    Page<ItemResponse> getAvailableItems(int page, int size);

}
