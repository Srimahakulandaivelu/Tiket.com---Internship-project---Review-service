package com.example.reviewService.service;

import com.example.reviewService.dto.request.ReviewCreateRequest;
import com.example.reviewService.dto.request.ReviewUpdateRequest;
import com.example.reviewService.dto.response.ReviewListResponse;
import com.example.reviewService.dto.response.ReviewResponse;
import com.example.reviewService.dto.response.ReviewSummaryResponse;
import com.example.reviewService.util.ApiResponse;

import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

public interface ReviewService {
    ApiResponse<ReviewResponse> createReview(ReviewCreateRequest request);

    ApiResponse<ReviewListResponse> getReviewsByVariant(String variantId, String merchantId, Pageable pageable);

    ApiResponse<ReviewListResponse> getReviewsByUser(String userId,Pageable pageable);

    ApiResponse<ReviewResponse> updateReview(String userId, String merchantId, String variantId, ReviewUpdateRequest request);

    ApiResponse<ReviewResponse> deleteReview(String reviewId, String userId);

    ApiResponse<ReviewSummaryResponse> getRatingSummary(String variantId, String merchantId);

    ApiResponse<ReviewResponse> getReview(String userId, String merchantId, String variantId);

}
