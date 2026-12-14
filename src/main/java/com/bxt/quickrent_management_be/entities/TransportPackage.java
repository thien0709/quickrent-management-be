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
@Table(name = "transport_packages", indexes = {
        @Index(name = "transport_service_id", columnList = "transport_service_id"),
        @Index(name = "sender_id", columnList = "sender_id"),
        @Index(name = "receipt_id", columnList = "receipt_id"),
        @Index(name = "rental_request_id", columnList = "rental_request_id")
})
public class TransportPackage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transport_service_id", nullable = false)
    private TransportService transportService;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receipt_id", nullable = false)
    private User receipt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_request_id")
    private RentalRequest rentalRequest;

    @Column(name = "from_latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal fromLatitude;

    @Column(name = "from_longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal fromLongitude;

    @Column(name = "to_latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal toLatitude;

    @Column(name = "to_longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal toLongitude;

    @Column(name = "package_weight", precision = 5, scale = 2)
    private BigDecimal packageWeight;

    @Lob
    @Column(name = "package_description")
    private String packageDescription;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "created_at")
    private Instant createdAt;

}