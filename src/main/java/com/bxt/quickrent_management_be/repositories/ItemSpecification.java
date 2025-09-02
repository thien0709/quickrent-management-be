// File: src/main/java/com/bxt/quickrent_management_be/repositories/ItemSpecification.java
package com.bxt.quickrent_management_be.repositories;

import com.bxt.quickrent_management_be.dto.request.ItemRequest;
import com.bxt.quickrent_management_be.entities.Item;
import org.springframework.data.jpa.domain.Specification;

public class ItemSpecification {

    private static final double EARTH_RADIUS_KM = 6371.0;

    public static Specification<Item> filterByRequest(ItemRequest request) {
        return (root, query, cb) -> {
            var predicates = cb.conjunction();

            if (request.getTitle() != null && !request.getTitle().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(cb.lower(root.get("title")), "%" + request.getTitle().toLowerCase() + "%"));
            }
            if (request.getDescription() != null && !request.getDescription().isBlank()) {
                predicates = cb.and(predicates,
                        cb.like(root.get("description"), "%" + request.getDescription() + "%"));
            }
            if (request.getDepositAmount() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("depositAmount"), request.getDepositAmount()));
            }
            if (request.getRentalPricePerHour() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("rentalPricePerHour"), request.getRentalPricePerHour()));
            }
            if (request.getConditionStatus() != null) {
                predicates = cb.and(predicates, cb.equal(root.get("conditionStatus"), request.getConditionStatus()));
            }

            return predicates;
        };
    }

    /** NEW: lọc theo bounding box nếu có centerLat/centerLng/radiusKm (query params) */
    public static Specification<Item> withinBoundingBox(Double centerLat, Double centerLng, Double radiusKm) {
        if (centerLat == null || centerLng == null || radiusKm == null) return null;

        return (root, query, cb) -> {
            // delta theo độ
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
            // bbox băng qua kinh tuyến ±180°: tách 2 khoảng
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
