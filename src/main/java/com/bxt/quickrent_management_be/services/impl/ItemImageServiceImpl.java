package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemImageResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.ItemImage;
import com.bxt.quickrent_management_be.repositories.ItemImageRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
public class ItemImageServiceImpl implements ItemImageService {
    @Autowired
    private ItemImageRepository itemImageRepository;

    @Autowired
    private CloudinaryService cloudinaryService;


    @Override
    public List<ItemImageResponse> getImagesByItem(Long itemId) {
        return itemImageRepository.findAllByItemId(itemId)
                .stream()
                .map(image -> {
                    ItemImageResponse dto = new ItemImageResponse();
                    dto.setId(image.getId());
                    dto.setImageUrl(image.getImageUrl());
                    dto.setIsPrimary(image.getIsPrimary());
                    return dto;
                }).collect(Collectors.toList());
    }

    @Override
    public void deleteImage(Long imageId) {
        this.itemImageRepository.deleteById(imageId);
    }

    @Override
    public void uploadImages(List<MultipartFile> files, Item item) {
        boolean isFirst = true;

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                String imageUrl = cloudinaryService.uploadFile(file);

                ItemImage itemImage = new ItemImage();
                itemImage.setImageUrl(imageUrl);
                itemImage.setItem(item);
                itemImage.setIsPrimary(isFirst);

                itemImageRepository.save(itemImage);

                isFirst = false;
            }
        }
    }

    @Override
    public void setPrimaryImage(Long itemId, Long imageId) {
        ItemImage primaryImage = itemImageRepository.findById(imageId)
                .orElseThrow(() -> new RuntimeException("Image not found"));


        itemImageRepository.save(primaryImage);
    }

    @Override
    public ItemImage getPrimaryImage(Long itemId) {
        ItemImage image = itemImageRepository.findPrimaryImageByItemId(itemId);
        if (image == null) {
            throw new RuntimeException("Primary image not found for item ID: " + itemId);
        }
        return image;
    }

    @Override
    public Optional<ItemImage> getImageById(Long imageId) {
        return itemImageRepository.findById(imageId);
    }

}
