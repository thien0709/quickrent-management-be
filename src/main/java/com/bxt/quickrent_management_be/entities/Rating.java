package com.bxt.quickrent_management_be.entities;

import com.bxt.quickrent_management_be.dto.enums.TransactionType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.ColumnDefault;

import java.time.Instant;

@Getter
@Setter
@Entity
@Table(name = "ratings",
        indexes = {
                @Index(name = "rater_id", columnList = "rater_id"),
                @Index(name = "rated_user_id", columnList = "rated_user_id"),
                @Index(name = "item_id", columnList = "item_id")
        },
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_rating_tx_rater", columnNames = {"transaction_type", "transaction_id", "rater_id"})
        }
)
public class Rating {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false)
    private TransactionType transactionType;

    @Column(name = "transaction_id", nullable = false)
    private Long transactionId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rater_id", nullable = false)
    private User rater;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rated_user_id", nullable = false)
    private User ratedUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id")
    private Item item;

    @Column(name = "rating_score")
    private Integer ratingScore;

    @Lob
    @Column(name = "review_comment")
    private String reviewComment;

    @ColumnDefault("CURRENT_TIMESTAMP(6)")
    @Column(name = "created_at")
    private Instant createdAt;

}