package com.bxt.quickrent_management_be.entities;

import com.bxt.quickrent_management_be.dto.enums.PaymentMethod;
import com.bxt.quickrent_management_be.dto.enums.RentalStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "rental_requests", indexes = {
        @Index(name = "item_id", columnList = "item_id"),
        @Index(name = "renter_id", columnList = "renter_id"),
        @Index(name = "idx_rental_item_status_time", columnList = "item_id, status, rental_start_time, rental_end_time")
})
public class RentalRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "renter_id", nullable = false)
    private User renter;

    @NotNull
    @Column(name = "rental_start_time", nullable = false)
    private Instant rentalStartTime;

    @NotNull
    @Column(name = "rental_end_time", nullable = false)
    private Instant rentalEndTime;

    @NotNull
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'PENDING'")
    @Column(name = "status")
    private RentalStatus status;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'CASH'")
    @Column(name = "payment_method")
    private PaymentMethod paymentMethod;

    @Column(name = "lat_from", precision = 10, scale = 8)
    private BigDecimal latFrom;

    @Column(name = "lng_from", precision = 11, scale = 8)
    private BigDecimal lngFrom;

    @Column(name = "lat_to", precision = 10, scale = 8)
    private BigDecimal latTo;

    @Column(name = "lng_to", precision = 11, scale = 8)
    private BigDecimal lngTo;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "updated_at")
    private Instant updatedAt;

}