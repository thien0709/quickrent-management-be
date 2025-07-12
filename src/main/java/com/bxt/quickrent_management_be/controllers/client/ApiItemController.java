package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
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
}
