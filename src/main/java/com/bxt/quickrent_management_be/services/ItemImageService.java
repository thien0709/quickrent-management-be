package com.bxt.quickrent_management_be.services;

import com.bxt.quickrent_management_be.dto.reponse.ItemImageResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.ItemImage;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface ItemImageService {
    List<ItemImageResponse> getImagesByItem(Long itemId);
    void deleteImage(Long imageId);
    void uploadImages(List<MultipartFile> files, Item item);
    void setPrimaryImage(Long itemId, Long imageId);
    ItemImage getPrimaryImage(Long itemId);
    Optional<ItemImage> getImageById(Long imageId);
}
