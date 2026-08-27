package com.example.reviewService.dto.request;

import jakarta.validation.constraints.*;

//used record to manage data between the layers and reduce the boilerplate code
public record ReviewCreateRequest (
    @NotBlank(message = "userId is required")
    String userId,

    @NotBlank(message = "variantId is required")
    String variantId,

    @NotBlank(message = "merchantId is required")
    String merchantId,

    @NotNull(message = "Rating is required")
    @Min(value = 1, message = "rating must be between 1 and 5")
    @Max(value = 5, message = "rating must be between 1 and 5")
    Integer rating,

    @Size(max = 2000, message = "reviewText must not exceed 2000 characters")
    String reviewText
){
}