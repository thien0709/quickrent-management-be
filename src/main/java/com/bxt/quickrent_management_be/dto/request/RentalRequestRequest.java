package com.bxt.quickrent_management_be.dto.request;

import java.math.BigDecimal;
import java.time.Instant;

public class RentalRequest {
    private Long itemId;
    private Long renterId;
    private Instant rentalStartTime;
    private Instant rentalEndTime;
    private BigDecimal totalPrice;
    private String chatRoomId;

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

    public String getChatRoomId() {
        return chatRoomId;
    }

    public void setChatRoomId(String chatRoomId) {
        this.chatRoomId = chatRoomId;
    }
}
