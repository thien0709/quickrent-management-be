package com.bxt.quickrent_management_be.entities;

import com.bxt.quickrent_management_be.dto.enums.TransactionImageType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

@Getter
@Setter
@Entity
@Table(name = "transactions_images", indexes = {
        @Index(name = "transaction_id", columnList = "transaction_id")
})
public class TransactionsImage {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    @JsonIgnore
    @JoinColumn(name = "transaction_id", nullable = false)
    private RentalTransaction transaction;

    @Enumerated(EnumType.STRING)
    @Lob
    @Column(name = "image_type", nullable = false)
    private TransactionImageType imageType;

    @Lob
    @Column(name = "image_url", nullable = false)
    private String imageUrl;

}