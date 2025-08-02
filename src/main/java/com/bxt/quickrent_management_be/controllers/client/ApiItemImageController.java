package com.bxt.quickrent_management_be.controllers.client;

import com.bxt.quickrent_management_be.dto.reponse.ItemImageResponse;
import com.bxt.quickrent_management_be.entities.ItemImage;
import com.bxt.quickrent_management_be.services.ItemImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api")
public class ApiItemImageController {

    @Autowired
    private ItemImageService itemImageService;


    @GetMapping("/items/{itemId}/images")
    public ResponseEntity<List<ItemImageResponse>> findAllByItemId(@PathVariable Long itemId) {
        List<ItemImageResponse> images = itemImageService.getImagesByItem(itemId);
        return ResponseEntity.ok(images);
    }

    @DeleteMapping("/items/{itemId}/images/{imageId}")
    public ResponseEntity<String> deleteImage(@PathVariable Long itemId, @PathVariable Long imageId) {
        Optional<ItemImage> itemImage = itemImageService.getImageById(imageId);

        if (itemImage.isPresent() && itemImage.get().getItem().getId().equals(itemId)) {
            itemImageService.deleteImage(imageId);
            return ResponseEntity.ok("Image deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Image not found or does not belong to the specified item");
        }
    }
    @GetMapping("/items/{itemId}/primary-image")
    public ResponseEntity<ItemImageResponse> getPrimaryImage(@PathVariable Long itemId) {
        ItemImageResponse primaryImage = itemImageService.getFirstImageByItem(itemId);
        if (primaryImage != null) {
            return ResponseEntity.ok(primaryImage);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(null);
        }
    }
}
