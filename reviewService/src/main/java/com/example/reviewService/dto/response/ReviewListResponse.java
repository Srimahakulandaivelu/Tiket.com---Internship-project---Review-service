package com.example.reviewService.dto.response;

import java.util.List;

public record ReviewListResponse(
        List<ReviewResponse> reviews,
        long totalCount,
        double averageRating
) {
}
