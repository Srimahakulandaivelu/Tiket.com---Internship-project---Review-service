package com.example.reviewService.dto.response;

public record ReviewSummaryResponse(
        String variantId,
        String merchantId,
        Double averageRating,
        Integer reviewCount
) {
}
