package com.bxt.quickrent_management_be.entities;

import jakarta.persistence.*;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "shared_rides", indexes = {
        @Index(name = "driver_id", columnList = "driver_id")
})
public class SharedRide {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private User driver;

    @Lob
    @Column(name = "from_address")
    private String fromAddress;

    @Column(name = "from_latitude", precision = 10, scale = 8)
    private BigDecimal fromLatitude;

    @Column(name = "from_longitude", precision = 11, scale = 8)
    private BigDecimal fromLongitude;

    @Lob
    @Column(name = "to_address")
    private String toAddress;

    @Column(name = "to_latitude", precision = 10, scale = 8)
    private BigDecimal toLatitude;

    @Column(name = "to_longitude", precision = 11, scale = 8)
    private BigDecimal toLongitude;

    @Column(name = "departure_time", nullable = false)
    private Instant departureTime;

    @ColumnDefault("1")
    @Column(name = "available_seats")
    private Integer availableSeats;

    @Column(name = "price_per_person", precision = 10, scale = 2)
    private BigDecimal pricePerPerson;

    @Lob
    @Column(name = "notes")
    private String notes;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getDriver() {
        return driver;
    }

    public void setDriver(User driver) {
        this.driver = driver;
    }

    public String getFromAddress() {
        return fromAddress;
    }

    public void setFromAddress(String fromAddress) {
        this.fromAddress = fromAddress;
    }

    public BigDecimal getFromLatitude() {
        return fromLatitude;
    }

    public void setFromLatitude(BigDecimal fromLatitude) {
        this.fromLatitude = fromLatitude;
    }

    public BigDecimal getFromLongitude() {
        return fromLongitude;
    }

    public void setFromLongitude(BigDecimal fromLongitude) {
        this.fromLongitude = fromLongitude;
    }

    public String getToAddress() {
        return toAddress;
    }

    public void setToAddress(String toAddress) {
        this.toAddress = toAddress;
    }

    public BigDecimal getToLatitude() {
        return toLatitude;
    }

    public void setToLatitude(BigDecimal toLatitude) {
        this.toLatitude = toLatitude;
    }

    public BigDecimal getToLongitude() {
        return toLongitude;
    }

    public void setToLongitude(BigDecimal toLongitude) {
        this.toLongitude = toLongitude;
    }

    public Instant getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(Instant departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getAvailableSeats() {
        return availableSeats;
    }

    public void setAvailableSeats(Integer availableSeats) {
        this.availableSeats = availableSeats;
    }

    public BigDecimal getPricePerPerson() {
        return pricePerPerson;
    }

    public void setPricePerPerson(BigDecimal pricePerPerson) {
        this.pricePerPerson = pricePerPerson;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}