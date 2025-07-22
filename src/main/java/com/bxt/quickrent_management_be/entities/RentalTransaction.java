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
@Table(name = "rental_transactions", uniqueConstraints = {
        @UniqueConstraint(name = "rental_request_id", columnNames = {"rental_request_id"}),
        @UniqueConstraint(name = "transaction_code", columnNames = {"transaction_code"})
})
public class RentalTransaction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rental_request_id", nullable = false)
    private RentalRequest rentalRequest;

    @Column(name = "transaction_code", length = 50)
    private String transactionCode;

    @ColumnDefault("'CASH'")
    @Lob
    @Column(name = "payment_method")
    private String paymentMethod;

    @ColumnDefault("'PENDING'")
    @Lob
    @Column(name = "payment_status")
    private String paymentStatus;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @ColumnDefault("0.00")
    @Column(name = "deposit_amount", precision = 10, scale = 2)
    private BigDecimal depositAmount;

    @ColumnDefault("CURRENT_TIMESTAMP")
    @Column(name = "created_at")
    private Instant createdAt;

}