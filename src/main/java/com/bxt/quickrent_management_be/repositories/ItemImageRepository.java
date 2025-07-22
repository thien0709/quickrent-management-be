package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.ItemImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ItemImageRepository extends JpaRepository<ItemImage, Long> {
    void deleteById(Long id);
    ItemImage findPrimaryImageByItemId(Long itemId);
    List<ItemImage> findAllByItemId(Long itemId);
}
