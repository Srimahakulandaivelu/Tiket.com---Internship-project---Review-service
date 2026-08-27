package com.example.reviewService.dto.response;

import com.example.reviewService.entity.ReviewStatus;

import java.time.LocalDateTime;

public record ReviewResponse (
      String reviewId,
      String userId,
      String variantId,
      String merchantId,
      Integer rating,
      String reviewText,
      ReviewStatus status,
      LocalDateTime createdAt,
      LocalDateTime updatedAt
){
}
