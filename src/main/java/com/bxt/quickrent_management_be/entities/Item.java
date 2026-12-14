package com.bxt.quickrent_management_be.entities;

import com.bxt.quickrent_management_be.dto.enums.ItemAvailability;
import com.bxt.quickrent_management_be.dto.enums.ItemCondition;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;
import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "items", indexes = {
        @Index(name = "owner_id", columnList = "owner_id"),
        @Index(name = "category_id", columnList = "category_id"),
        @Index(name = "index_item_title", columnList = "title")
})
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(name = "title", nullable = false)
    private String title;

    @Lob
    @Column(name = "description")
    private String description;

    @Lob
    @Column(name = "image_primary")
    private String imagePrimary;

    @ColumnDefault("0.00")
    @Column(name = "deposit_amount", precision = 10, scale = 2)
    private BigDecimal depositAmount;

    @Column(name = "rental_price_per_hour", nullable = false, precision = 10, scale = 2)
    private BigDecimal rentalPricePerHour;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'GOOD'")
    @Column(name = "condition_status")
    private ItemCondition conditionStatus;

    @Enumerated(EnumType.STRING)
    @ColumnDefault("'AVAILABLE'")
    @Column(name = "availability_status")
    private ItemAvailability availabilityStatus;

    @Column(name = "lat", precision = 10, scale = 8)
    private BigDecimal lat;

    @Column(name = "lng", precision = 11, scale = 8)
    private BigDecimal lng;

    @ColumnDefault("1")
    @Column(name = "is_active")
    private Boolean isActive;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "created_at")
    private Instant createdAt;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "updated_at")
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

}