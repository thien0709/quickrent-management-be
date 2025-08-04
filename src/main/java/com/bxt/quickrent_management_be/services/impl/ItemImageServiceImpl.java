package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.dto.reponse.ItemImageResponse;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.ItemImage;
import com.bxt.quickrent_management_be.mappers.ItemImageMapper;
import com.bxt.quickrent_management_be.repositories.ItemImageRepository;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ItemImageServiceImpl implements ItemImageService {
    @Autowired
    private ItemImageRepository itemImageRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private ItemImageMapper itemImageMapper;

    @Override
    public List<ItemImageResponse> getImagesByItem(Long itemId) {
        List<ItemImage> images = itemImageRepository.findAllByItemId(itemId);
        return itemImageMapper.toResponseList(images);
    }

    @Override
    public void deleteImage(Long imageId) {
        this.itemImageRepository.deleteById(imageId);
    }

    @Override
    public String uploadImages(List<MultipartFile> files, Item item) {
        if (files == null || files.isEmpty()) {
            return null;
        }
        String primaryImageUrl = null;
        boolean isFirstImage = true;

        for (MultipartFile file : files) {
            if (file != null && !file.isEmpty()) {
                String imageUrl = cloudinaryService.uploadFile(file);
                if (isFirstImage) {
                    primaryImageUrl = imageUrl;
                    isFirstImage = false;
                }

                ItemImage itemImage = new ItemImage();
                itemImage.setImageUrl(imageUrl);
                itemImage.setItem(item);
                itemImageRepository.save(itemImage);
            }
        }

        return primaryImageUrl;
    }

    @Override
    public Optional<ItemImage> getImageById(Long imageId) {
        return itemImageRepository.findById(imageId);
    }

    @Override
    public ItemImageResponse getFirstImageByItem(Long itemId) {
        List<ItemImage> images = itemImageRepository.findAllByItemId(itemId);
        return images.stream()
                .findFirst()
                .map(itemImageMapper::toResponse)
                .orElse(null);
    }

}
