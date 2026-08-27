package com.example.reviewService.controller;

import com.example.reviewService.dto.request.ReviewCreateBody;
import com.example.reviewService.dto.request.ReviewCreateRequest;
import com.example.reviewService.dto.request.ReviewUpdateRequest;
import com.example.reviewService.dto.response.ReviewListResponse;
import com.example.reviewService.dto.response.ReviewResponse;
import com.example.reviewService.service.ReviewService;
import com.example.reviewService.util.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Pageable;


@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService service;

    @PostMapping("/{userId}/{merchantId}/{variantId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @PathVariable String userId,
            @PathVariable String merchantId,
            @PathVariable String variantId,
            @Valid @RequestBody ReviewCreateBody body
    ) {

        ReviewCreateRequest request =
                new ReviewCreateRequest(
                        userId,
                        variantId,
                        merchantId,
                        body.rating(),
                        body.reviewText()
                );

        ApiResponse<ReviewResponse> response =
                service.createReview(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/variant/{variantId}")
    public ResponseEntity<ApiResponse<ReviewListResponse>> getReviewsByVariantId(@PathVariable String variantId, @RequestParam(required = false)String merchantId, @RequestParam(defaultValue =  "0")int page, @RequestParam(defaultValue = "10")int size){
        Pageable pageable = PageRequest.of(page, size);

        ApiResponse<ReviewListResponse> response = service.getReviewsByVariant(variantId, merchantId, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<ReviewListResponse>> getReviewsByUserId(@PathVariable String userId, @RequestParam(defaultValue =  "0")int page, @RequestParam(defaultValue = "10")int size){
        Pageable pageable = PageRequest.of(page, size);

        ApiResponse<ReviewListResponse> response = service.getReviewsByUser(userId, pageable);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{userId}/{merchantId}/{variantId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> getReview(
            @PathVariable String userId,
            @PathVariable String merchantId,
            @PathVariable String variantId
    ) {

        ApiResponse<ReviewResponse> response =
                service.getReview(
                        userId,
                        merchantId,
                        variantId
                );

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{userId}/{merchantId}/{variantId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable String userId,
            @PathVariable String merchantId,
            @PathVariable String variantId,
            @Valid @RequestBody ReviewUpdateRequest request
    ) {

        ApiResponse<ReviewResponse> response =
                service.updateReview(
                        userId,
                        merchantId,
                        variantId,
                        request
                );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{reviewId}")
    public ResponseEntity<ApiResponse<ReviewResponse>> deleteReview(@PathVariable String reviewId, @RequestParam String userId){
        ApiResponse<ReviewResponse> response = service.deleteReview(reviewId, userId);

        return ResponseEntity.ok(response);
    }


}
