package com.example.reviewService.dto.request;

import jakarta.validation.constraints.*;

public record ReviewCreateBody(
        @NotNull
        @Min(1)
        @Max(5)
        Integer rating,

        @NotBlank
        @Size(max = 2000)
        String reviewText
) {}