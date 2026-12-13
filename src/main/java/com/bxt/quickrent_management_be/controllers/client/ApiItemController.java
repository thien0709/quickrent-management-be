package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.configs.AppConstants;
import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.mappers.ItemMapper;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.ItemService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ApiItemController {

    @Autowired
    private ItemService itemService;
    @Autowired
    private ItemMapper itemMapper;

    @PostMapping(value = "/items", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ItemResponse> addItem(
            @RequestPart("req") @Valid ItemRequest req,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal JwtPrincipal principal
    ) {
        ItemResponse newItem = itemService.addItem(req, images, principal.userId());
        return ResponseEntity.status(HttpStatus.CREATED).body(newItem);
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ItemResponse> getItemById(@PathVariable("id") Long id) {
        ItemResponse item = itemService.getItemById(id);
        return ResponseEntity.ok(item);
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<?> updateItem(
            @PathVariable("id") Long id,
            @ModelAttribute ItemRequest itemRequest,
            @AuthenticationPrincipal JwtPrincipal principal
    ) {
        ItemResponse newItem = itemService.editItem(id, itemRequest, principal.userId());
        return ResponseEntity.ok(newItem);
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<?> deleteItem(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal JwtPrincipal principal
    ) {
        itemService.deleteItem(id, principal.userId());
        return ResponseEntity.ok("Item deleted successfully");
    }

    @PostMapping("/items/search")
    public ResponseEntity<Page<ItemResponse>> searchItems(
            @RequestBody ItemRequest request,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page,
            @RequestParam(required = false) Double centerLat,
            @RequestParam(required = false) Double centerLng,
            @RequestParam(required = false) Double radiusKm
    ) {
        Page<ItemResponse> result = itemService.searchItems(
                request,
                page,
                AppConstants.DEFAULT_PAGE_SIZE,
                centerLat,
                centerLng,
                radiusKm
        );
        return ResponseEntity.ok(result);
    }

    @GetMapping("/items/categories/{categoryId}")
    public ResponseEntity<PageResponse<ItemResponse>> getItemsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page
    ) {
        Page<ItemResponse> result = itemService.getItemsByCategory(categoryId, page, AppConstants.DEFAULT_PAGE_SIZE);
        return ResponseEntity.ok(itemMapper.toPageResponse(result));
    }

    @GetMapping("/items/available")
    public ResponseEntity<PageResponse<ItemResponse>> getActiveItems(
            @RequestParam(defaultValue = AppConstants.DEFAULT_PAGE_NUMBER) int page
    ) {
        Page<ItemResponse> result = itemService.getAvailableItems(page, AppConstants.DEFAULT_PAGE_SIZE);
        return ResponseEntity.ok(itemMapper.toPageResponse(result));
    }
}