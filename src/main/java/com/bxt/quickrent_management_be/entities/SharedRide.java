package com.bxt.quickrent_management_be.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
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

}