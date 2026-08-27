package com.example.reviewService.kafka.event;

import java.math.BigDecimal;

public record ReviewCreatedEvent(
        String reviewId,
        String merchantId,
        String variantId,
        BigDecimal averageRating,
        Integer reviewCount
) {
}