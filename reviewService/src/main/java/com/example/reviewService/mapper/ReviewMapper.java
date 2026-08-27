package com.example.reviewService.mapper;

import com.example.reviewService.dto.request.ReviewCreateRequest;
import com.example.reviewService.dto.response.ReviewResponse;
import com.example.reviewService.entity.Review;
import com.example.reviewService.entity.ReviewStatus;
import org.springframework.stereotype.Component;

@Component
public class ReviewMapper {
    public Review toEntity(ReviewCreateRequest request){
        return Review.builder().userId(request.userId())
                .variantId(request.variantId())
                .merchantId(request.merchantId())
                .rating(request.rating())
                .reviewText(request.reviewText())
                .status(ReviewStatus.ACTIVE)
                .build();
    }

    public ReviewResponse toResponse(Review review){
        return new ReviewResponse(
                review.getReviewId(),
                review.getUserId(),
                review.getVariantId(),
                review.getMerchantId(),
                review.getRating(),
                review.getReviewText(),
                review.getStatus(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
