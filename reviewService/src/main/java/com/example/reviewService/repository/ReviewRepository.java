package com.example.reviewService.repository;

import com.example.reviewService.entity.Review;
import com.example.reviewService.entity.ReviewStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ReviewRepository
        extends JpaRepository<Review, String> {

    boolean existsByUserIdAndVariantIdAndMerchantId(
            String userId,
            String variantId,
            String merchantId
    );

    Optional<Review>
    findByUserIdAndMerchantIdAndVariantIdAndStatus(
            String userId,
            String merchantId,
            String variantId,
            ReviewStatus status
    );

    Optional<Review> findByReviewIdAndUserId(
            String reviewId,
            String userId
    );


    // ----------------------------------------
    // Aggregate rating for Merchant Service
    // ----------------------------------------

    @Query("""
            SELECT AVG(r.rating)
            FROM Review r
            WHERE r.variantId = :variantId
              AND r.merchantId = :merchantId
              AND r.status = :status
            """)
    Double findAverageRating(
            @Param("variantId")
            String variantId,

            @Param("merchantId")
            String merchantId,

            @Param("status")
            ReviewStatus status
    );


    long countByVariantIdAndMerchantIdAndStatus(
            String variantId,
            String merchantId,
            ReviewStatus status
    );

    Page<Review> findByUserIdAndStatus(String userId, ReviewStatus reviewStatus, Pageable pageable);

    Page<Review> findByVariantIdAndStatus(String variantId, ReviewStatus reviewStatus, Pageable pageable);

    Page<Review> findByVariantIdAndMerchantIdAndStatus(String variantId, String merchantId, ReviewStatus reviewStatus, Pageable pageable);
}