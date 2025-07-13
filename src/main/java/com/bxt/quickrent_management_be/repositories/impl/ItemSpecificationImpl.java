//package com.bxt.quickrent_management_be.repositories.impl;
//
//import com.bxt.quickrent_management_be.dto.request.ItemRequest;
//import com.bxt.quickrent_management_be.entities.Item;
//import com.bxt.quickrent_management_be.repositories.ItemSpecification;
//import org.springframework.data.jpa.domain.Specification;
//import org.springframework.stereotype.Repository;
//
//@Repository
//public class ItemSpecificationImpl implements ItemSpecification {
//
//    public static Specification<Item> filterByRequest(ItemRequest request) {
//        return (root, query, cb) -> {
//            var predicates = cb.conjunction();
//
//            if (request.getOwnerId() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("owner").get("id"), request.getOwnerId()));
//            }
//
//            if (request.getCategoryId() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("category").get("id"), request.getCategoryId()));
//            }
//
//            if (request.getTitle() != null && !request.getTitle().isBlank()) {
//                predicates = cb.and(predicates, cb.like(cb.lower(root.get("title")), "%" + request.getTitle().toLowerCase() + "%"));
//            }
//
//            if (request.getDescription() != null && !request.getDescription().isBlank()) {
//                predicates = cb.and(predicates, cb.like(cb.lower(root.get("description")), "%" + request.getDescription().toLowerCase() + "%"));
//            }
//
//            if (request.getDepositAmount() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("depositAmount"), request.getDepositAmount()));
//            }
//
//            if (request.getConditionStatus() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("conditionStatus"), request.getConditionStatus()));
//            }
//
//            if (request.getAvailabilityStatus() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("availabilityStatus"), request.getAvailabilityStatus()));
//            }
//
//            if (request.getActive() != null) {
//                predicates = cb.and(predicates, cb.equal(root.get("isActive"), request.getActive()));
//            }
//
//            return predicates;
//        };
//    }
//}
