package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.common.utils.EnumUtils;
import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.ItemCondition;
import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import com.bxt.quickrent_management_be.exception.ErrorCode;
import org.springframework.data.jpa.domain.Specification;

public class ItemSpecification {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public static Specification<Item> filterByRequest(ItemRequest request) {
        return (root, query, cb) -> {
            var predicates = cb.and(cb.conjunction(), cb.isNull(root.get("deletedAt")));
            if (request == null) {
                return predicates;
            }

            if (request.getCategoryId() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("category").get("id"), request.getCategoryId()));
            }
            if (request.getTitle() != null && !request.getTitle().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("title")), "%" + request.getTitle().toLowerCase() + "%"));
            }
            if (request.getDescription() != null && !request.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("description")), "%" + request.getDescription().toLowerCase() + "%"));
            }
            if (request.getDepositAmount() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("depositAmount"), request.getDepositAmount()));
            }
            if (request.getRentalPricePerHour() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("rentalPricePerHour"), request.getRentalPricePerHour()));
            }
            if (request.getConditionStatus() != null && !request.getConditionStatus().isBlank()) {
                ItemCondition condition = EnumUtils.parseOrThrow(
                        ItemCondition.class, request.getConditionStatus(), ErrorCode.INVALID_REQUEST);
                predicates = cb.and(predicates, cb.equal(root.get("conditionStatus"), condition));
            }
            if (request.getAvailabilityStatus() != null && !request.getAvailabilityStatus().isBlank()) {
                ItemAvailability availability = EnumUtils.parseOrThrow(
                        ItemAvailability.class, request.getAvailabilityStatus(), ErrorCode.INVALID_REQUEST);
                predicates = cb.and(predicates, cb.equal(root.get("availabilityStatus"), availability));
            }
            if (request.getIsActive() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("isActive"), request.getIsActive()));
            }

            return predicates;
        };
    }

    public static Specification<Item> withinBoundingBox(Double centerLat, Double centerLng, Double radiusKm) {
        if (centerLat == null || centerLng == null || radiusKm == null) return null;

        return (root, query, cb) -> {
            double dLat = Math.toDegrees(radiusKm / EARTH_RADIUS_KM);
            double cos = Math.cos(Math.toRadians(centerLat));
            double dLng = (cos == 0.0) ? 180.0 : Math.toDegrees(radiusKm / (EARTH_RADIUS_KM * cos));

            double minLat = clamp(centerLat - dLat, -90.0, 90.0);
            double maxLat = clamp(centerLat + dLat, -90.0, 90.0);
            double minLng = wrapLng(centerLng - dLng);
            double maxLng = wrapLng(centerLng + dLng);

            if (minLng <= maxLng) {
                return cb.and(
                        cb.between(root.get("lat"), minLat, maxLat),
                        cb.between(root.get("lng"), minLng, maxLng)
                );
            }
            return cb.and(
                    cb.between(root.get("lat"), minLat, maxLat),
                    cb.or(
                            cb.between(root.get("lng"), minLng, 180.0),
                            cb.between(root.get("lng"), -180.0, maxLng)
                    )
            );
        };
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    private static double wrapLng(double lng) {
        double x = lng;
        while (x > 180.0) x -= 360.0;
        while (x < -180.0) x += 360.0;
        return x;
    }
}
