package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    Page<Item> findByAvailabilityStatus(ItemAvailability status, Pageable pageable);
    Page<Item> findByCategory(Category category, Pageable pageable);
    boolean existsByCategoryId(Long categoryId);

    Long countByAvailabilityStatus(ItemAvailability availability);
}