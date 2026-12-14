package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.entities.Category;
import com.bxt.quickrent_management_be.entities.Item;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    @EntityGraph(attributePaths = {"owner", "category"})
    Optional<Item> findByIdAndDeletedAtIsNull(Long id);

    @EntityGraph(attributePaths = {"owner", "category"})
    List<Item> findAllByDeletedAtIsNull();

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Item i WHERE i.id = :id AND i.deletedAt IS NULL")
    Optional<Item> findByIdAndDeletedAtIsNullForUpdate(@Param("id") Long id);

    @Override
    @EntityGraph(attributePaths = {"owner", "category"})
    Page<Item> findAll(Specification<Item> spec, Pageable pageable);

    Page<Item> findByAvailabilityStatus(ItemAvailability status, Pageable pageable);

    @EntityGraph(attributePaths = {"owner", "category"})
    Page<Item> findByAvailabilityStatusAndDeletedAtIsNull(ItemAvailability status, Pageable pageable);

    Page<Item> findByCategory(Category category, Pageable pageable);

    @EntityGraph(attributePaths = {"owner", "category"})
    Page<Item> findByCategoryAndDeletedAtIsNull(Category category, Pageable pageable);

    boolean existsByCategoryId(Long categoryId);
    boolean existsByCategoryIdAndDeletedAtIsNull(Long categoryId);

    Long countByAvailabilityStatus(ItemAvailability availability);
    Long countByAvailabilityStatusAndDeletedAtIsNull(ItemAvailability availability);
    long countByDeletedAtIsNull();
}
