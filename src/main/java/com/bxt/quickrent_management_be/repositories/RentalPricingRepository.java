package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.entities.RentalPricing;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RentalPricingRepository extends JpaRepository<RentalPricing,Long> {
    List<RentalPricing> findAllByItemId(Long itemId);
}
