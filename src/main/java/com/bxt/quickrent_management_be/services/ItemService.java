package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.util.List;


public interface ItemService {
    Page<ItemResponse> searchItems(ItemRequest request, int page, int size);
    boolean addItem(ItemRequest item);
    boolean editItem(Long id, ItemRequest item);
    boolean deleteItem(Long id);
}
