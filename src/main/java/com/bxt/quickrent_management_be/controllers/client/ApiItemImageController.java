package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.common.dto.ApiResponse;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.services.ItemImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ApiItemImageController {

    private final ItemImageService itemImageService;

    @GetMapping("/items/{itemId}/images")
    public ResponseEntity<ApiResponse<List<String>>> findAllByItemId(@PathVariable Long itemId) {
        List<String> images = itemImageService.getImagesByItem(itemId);
        return ResponseEntity.ok(ApiResponse.ok(images));
    }

    @DeleteMapping("/items/{itemId}/images/{imageId}")
    public ResponseEntity<ApiResponse<Void>> deleteImage(
            @PathVariable Long itemId,
            @PathVariable Long imageId,
            @AuthenticationPrincipal JwtPrincipal principal) {
        itemImageService.deleteImage(itemId, imageId, principal);
        return ResponseEntity.ok(ApiResponse.ok("Image deleted successfully", null));
    }
}
