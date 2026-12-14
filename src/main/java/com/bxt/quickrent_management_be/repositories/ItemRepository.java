package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    Optional<Item> findByIdAndDeletedAtIsNull(Long id);

    Page<Item> findByAvailabilityStatus(ItemAvailability status, Pageable pageable);
    Page<Item> findByAvailabilityStatusAndDeletedAtIsNull(ItemAvailability status, Pageable pageable);

    Page<Item> findByCategory(Category category, Pageable pageable);
    Page<Item> findByCategoryAndDeletedAtIsNull(Category category, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
    boolean existsByCategoryIdAndDeletedAtIsNull(Long categoryId);

    Long countByAvailabilityStatus(ItemAvailability availability);
    Long countByAvailabilityStatusAndDeletedAtIsNull(ItemAvailability availability);
}
