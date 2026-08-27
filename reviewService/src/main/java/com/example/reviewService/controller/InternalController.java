package com.example.reviewService.controller;

import com.example.reviewService.dto.response.ReviewSummaryResponse;
import com.example.reviewService.service.ReviewService;
import com.example.reviewService.util.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/reviews")
@RequiredArgsConstructor
public class InternalController {
    public final ReviewService service;

    @GetMapping("/summary")
    public ResponseEntity<ApiResponse<ReviewSummaryResponse>> getRatingSummary(@RequestParam String variantId, @RequestParam String merchantId){
        ApiResponse<ReviewSummaryResponse> response = service.getRatingSummary(variantId, merchantId);

        return ResponseEntity.ok(response);
    }
}
