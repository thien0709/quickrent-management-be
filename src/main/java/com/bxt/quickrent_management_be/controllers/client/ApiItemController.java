package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiItemController {

    @Autowired
    private ItemService itemService;

    @PostMapping("/items")  
    public String addItem(@ModelAttribute ItemRequest item) {
        this.itemService.addItem(item);
             return "Item added successfully";
    }

    @PatchMapping("/items/{id}")
    public String updateItem(
            @PathVariable("id") Long id,
            @ModelAttribute ItemRequest itemRequest
    ) {
        this.itemService.editItem(id, itemRequest);
        return "Item updated successfully";
    }

    @DeleteMapping("/items/{id}")
    public String deleteItem(@PathVariable("id") Long id) {
        this.itemService.deleteItem(id);
        return "Item deleted successfully";
    }

    @PostMapping("/items/search")
    public Page<ItemResponse> searchItems(
            @ModelAttribute ItemRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return itemService.searchItems(request, page, size);
    }

}
