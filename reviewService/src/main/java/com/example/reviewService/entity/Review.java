package com.example.reviewService.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Generated;

import java.time.LocalDateTime;

@Table(
       name = "reviews",
       indexes = {
               @Index(name = "idx_reviews_variant_merchant", columnList="variant_id, merchant_id"),
               @Index(name = "idx_reviews_user_id", columnList="user_id")
       },
        uniqueConstraints = {
               @UniqueConstraint(
                       name = "unique_review_user_variant_merchant",
                       columnNames = {
                               "user_id",
                               "variant-id",
                               "merchant_id"
                       }
               )
        }
)
@Entity
@Setter
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Review {
    @Id
    @Generated
    @Column(name="review_id", nullable = false, updatable= false, length = 20)
    private String reviewId;

    @Column(name = "user_id", nullable = false)
    private String userId;

    @Column(name = "variant_id", nullable = false)
    private String variantId;

    @Column(name = "merchant_id", nullable = false)
    private String merchantId;

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "review_text",columnDefinition = "TEXT")
    private String reviewText;

    @Enumerated(EnumType.STRING)
    private ReviewStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate(){
        LocalDateTime now = LocalDateTime.now();

        createdAt = now;
        updatedAt = now;

        if(status == null){
            status = ReviewStatus.ACTIVE;
        }
    }

    @PreUpdate
    protected void onUpdate(){
        updatedAt = LocalDateTime.now();
    }
}
