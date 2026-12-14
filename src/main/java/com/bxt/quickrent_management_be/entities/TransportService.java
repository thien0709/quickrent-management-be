package com.bxt.quickrent_management_be.entities;

import com.bxt.quickrent_management_be.dto.enums.TransportStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "transport_services", indexes = {
        @Index(name = "driver_id", columnList = "driver_id"),
        @Index(name = "idx_transport_status_depart", columnList = "status, depart_time")
})
public class TransportService {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "driver_id", nullable = false)
    private User driver;

    @Column(name = "from_latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal fromLatitude;

    @Column(name = "from_longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal fromLongitude;

    @Column(name = "to_latitude", nullable = false, precision = 10, scale = 8)
    private BigDecimal toLatitude;

    @Column(name = "to_longitude", nullable = false, precision = 11, scale = 8)
    private BigDecimal toLongitude;

    @Column(name = "depart_time", nullable = false)
    private Instant departTime;

    @Column(name = "available_seat", nullable = false)
    private Long availableSeat;

    @Lob
    @Column(name = "description")
    private String description;

    @Column(name = "delivery_fee", precision = 10, scale = 2)
    private BigDecimal deliveryFee;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'PENDING'")
    @Column(name = "status")
    private TransportStatus status;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "created_at")
    private Instant createdAt;

}