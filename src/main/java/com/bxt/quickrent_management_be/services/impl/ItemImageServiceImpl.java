package com.bxt.quickrent_management_be.services.impl;

import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.entities.ItemImage;
import com.bxt.quickrent_management_be.exception.BusinessException;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import com.bxt.quickrent_management_be.repositories.ItemImageRepository;
import com.bxt.quickrent_management_be.security.JwtPrincipal;
import com.bxt.quickrent_management_be.security.utils.SecurityUtils;
import com.bxt.quickrent_management_be.services.CloudinaryService;
import com.bxt.quickrent_management_be.services.ItemImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ItemImageServiceImpl implements ItemImageService {

    private final ItemImageRepository itemImageRepository;
    private final CloudinaryService cloudinaryService;

    @Override
    public List<String> getImagesByItem(Long itemId) {
        List<ItemImage> images = itemImageRepository.findAllByItemId(itemId);
        return images.stream()
                .map(ItemImage::getImageUrl)
                .toList();
    }

    @Override
    @Transactional
    public void deleteImage(Long imageId) {
        this.itemImageRepository.deleteById(imageId);
    }

    @Override
    @Transactional
    public void deleteImage(Long itemId, Long imageId, JwtPrincipal principal) {
        ItemImage itemImage = itemImageRepository.findById(imageId)
                .orElseThrow(() -> new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Image not found with id: " + imageId));

        if (itemImage.getItem() == null || !itemImage.getItem().getId().equals(itemId)) {
            throw new BusinessException(ErrorCode.ITEM_NOT_FOUND, "Image does not belong to the specified item");
        }

        Long ownerId = itemImage.getItem().getOwner() != null ? itemImage.getItem().getOwner().getId() : null;
        SecurityUtils.assertOwnerOrAdmin(principal, ownerId, "Bạn không có quyền xóa ảnh sản phẩm của người khác");

        itemImageRepository.delete(itemImage);
    }

    @Override
    @Transactional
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
}
