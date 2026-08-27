package com.example.reviewService.kafka.event;

public record ReviewUpdatedEvent(
        String reviewId,
        String variantId,
        String merchantId,
        java.math.BigDecimal oldRating,
        Integer newRating
) {
}
