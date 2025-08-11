package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.ItemResponse;
import com.bxt.quickrent_management_be.dto.reponse.PageResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.services.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ApiItemController {

    @Autowired
    private ItemService itemService;

    @PostMapping("/items")
    public ResponseEntity<?> addItem(@ModelAttribute ItemRequest item) {
        ItemResponse newItem  = itemService.addItem(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(newItem);
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<?> updateItem(
            @PathVariable("id") Long id,
            @ModelAttribute ItemRequest itemRequest
    ) {
        ItemResponse newItem = itemService.editItem(id, itemRequest);
        return ResponseEntity.ok(newItem);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable("id") Long id) {
        itemService.deleteItem(id);
        return ResponseEntity.ok("Item deleted successfully");
    }

    @PostMapping("/items/search")
    public ResponseEntity<Page<ItemResponse>> searchItems(
            @RequestBody ItemRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ItemResponse> result = itemService.searchItems(request, page, size);
        return ResponseEntity.ok(result);
    }
    @GetMapping("/items/available")
    public ResponseEntity<PageResponse<ItemResponse>> getActiveItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Page<ItemResponse> result = itemService.getAvailableItems(page, size);
        PageResponse<ItemResponse> response = new PageResponse<>(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages(),
                result.isLast()
        );
        return ResponseEntity.ok(response);
    }

}
