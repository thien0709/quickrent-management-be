package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.common.utils.PaginationUtils;
import com.bxt.quickrent_management_be.common.validation.OnCreate;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.dto.response.ItemRatingsResponse;
import com.bxt.quickrent_management_be.dto.response.ItemResponse;
import com.bxt.quickrent_management_be.dto.response.PageResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.ItemService;
import com.bxt.quickrent_management_be.services.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiItemController {

    private final ItemService itemService;
    private final RatingService ratingService;

    @PostMapping(value = "/items", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<ItemResponse>> addItem(
            @RequestPart("req") @Validated(OnCreate.class) ItemRequest req,
            @RequestPart(value = "images", required = false) List<MultipartFile> images,
            @AuthenticationPrincipal JwtPrincipal principal) {
        ItemResponse newItem = itemService.addItem(req, images, SecurityUtils.requireUserId(principal));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Tạo sản phẩm thành công", newItem));
    }

    @GetMapping("/items/{id}")
    public ResponseEntity<ApiResponse<ItemResponse>> getItemById(@PathVariable("id") Long id) {
        ItemResponse item = itemService.getItemById(id);
        return ResponseEntity.ok(ApiResponse.ok(item));
    }

    @PatchMapping("/items/{id}")
    public ResponseEntity<ApiResponse<ItemResponse>> updateItem(
            @PathVariable("id") Long id,
            @ModelAttribute @Valid ItemRequest itemRequest,
            @AuthenticationPrincipal JwtPrincipal principal) {
        ItemResponse updatedItem = itemService.editItem(id, itemRequest, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(ApiResponse.ok("Cập nhật sản phẩm thành công", updatedItem));
    }

    @DeleteMapping("/items/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteItem(
            @PathVariable("id") Long id,
            @AuthenticationPrincipal JwtPrincipal principal) {
        itemService.deleteItem(id, SecurityUtils.requireUserId(principal));
        return ResponseEntity.ok(ApiResponse.ok("Item deleted successfully", null));
    }

    @PostMapping("/items/search")
    public ResponseEntity<ApiResponse<PageResponse<ItemResponse>>> searchItems(
            @RequestBody @Valid ItemRequest request,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Double centerLat,
            @RequestParam(required = false) Double centerLng,
            @RequestParam(required = false) Double radiusKm) {
        Page<ItemResponse> result = itemService.searchItems(
                request,
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size),
                centerLat,
                centerLng,
                radiusKm
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/items/categories/{categoryId}")
    public ResponseEntity<ApiResponse<PageResponse<ItemResponse>>> getItemsByCategory(
            @PathVariable Long categoryId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ItemResponse> result = itemService.getItemsByCategory(
                categoryId,
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/items/available")
    public ResponseEntity<ApiResponse<PageResponse<ItemResponse>>> getActiveItems(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ItemResponse> result = itemService.getAvailableItems(
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(PageResponse.from(result)));
    }

    @GetMapping("/items/{itemId}/ratings")
    public ResponseEntity<ApiResponse<ItemRatingsResponse>> getItemRatings(
            @PathVariable Long itemId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        ItemRatingsResponse result = ratingService.getItemRatings(
                itemId,
                PaginationUtils.sanitizePage(page),
                PaginationUtils.sanitizeSize(size)
        );
        return ResponseEntity.ok(ApiResponse.ok(result));
    }
}
