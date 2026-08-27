package com.example.reviewService.exception;

public class DuplicatedReviewException extends RuntimeException {
    public DuplicatedReviewException() {
        super("User has already reviewed this variant for this merchant");
    }
}
