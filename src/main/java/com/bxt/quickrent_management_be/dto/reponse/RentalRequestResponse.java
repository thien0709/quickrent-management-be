package com.bxt.quickrent_management_be.dto.reponse;

import java.math.BigDecimal;
import java.time.Instant;

public class RentalResponse {
    private Long id;
    private Long itemId;
    private Long renterId;
    private Instant rentalStartTime;
    private Instant rentalEndTime;
    private BigDecimal totalPrice;
    private String status;
    private String chatRoomId;
    private Instant createdAt;
    private Instant updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getItemId() {
        return itemId;
    }

    public void setItemId(Long itemId) {
        this.itemId = itemId;
    }

    public Long getRenterId() {
        return renterId;
    }

    public void setRenterId(Long renterId) {
        this.renterId = renterId;
    }

    public Instant getRentalStartTime() {
        return rentalStartTime;
    }

    public void setRentalStartTime(Instant rentalStartTime) {
        this.rentalStartTime = rentalStartTime;
    }

    public Instant getRentalEndTime() {
        return rentalEndTime;
    }

    public void setRentalEndTime(Instant rentalEndTime) {
        this.rentalEndTime = rentalEndTime;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getChatRoomId() {
        return chatRoomId;
    }

    public void setChatRoomId(String chatRoomId) {
        this.chatRoomId = chatRoomId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
