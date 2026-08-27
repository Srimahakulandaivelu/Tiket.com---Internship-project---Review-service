package com.example.reviewService.kafka.event;

public record ReviewDeletedEvent(
        String reviewId,
        String variantId,
        String merchantId,
        java.math.BigDecimal bigDecimal, Integer rating
) {
}
