package com.example.reviewService.exception;

import com.example.reviewService.util.ApiResponse;
import com.example.reviewService.util.CorrelationIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class GlobalExceptionHandler{
    private final CorrelationIdUtil correlationIdUtil;

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Object>> handleValidation(MethodArgumentNotValidException ex){
        String message = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));

        return buildError(
                HttpStatus.BAD_REQUEST,
                "VALIDATION_ERROR",
                message
        );
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleGeneric(
            Exception ex
    ) {

        log.error(
                "Unexpected error occurred. correlationId={}",
                correlationIdUtil.getOrCreate(),
                ex
        );

        return buildError(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "An unexpected error occurred"
        );
    }

    @ExceptionHandler(ReviewNotFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNotFound(
            ReviewNotFoundException ex
    ) {

        return buildError(
                HttpStatus.NOT_FOUND,
                "NOT_FOUND",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DuplicatedReviewException.class)
    public ResponseEntity<ApiResponse<Object>> handleDuplicate(
            DuplicatedReviewException ex
    ) {

        return buildError(
                HttpStatus.CONFLICT,
                "DUPLICATE_REVIEW",
                ex.getMessage()
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrity(
            DataIntegrityViolationException ex
    ) {

        return buildError(
                HttpStatus.CONFLICT,
                "DATA_INTEGRITY_ERROR",
                "The review could not be saved because it violates a database constraint"
        );
    }


    private ResponseEntity<ApiResponse<Object>> buildError(
            HttpStatus status,
            String errorCode,
            String message
    ) {

        String correlationId = correlationIdUtil.getOrCreate();

        ApiResponse<Object> response = ApiResponse.error(
                errorCode,
                message,
                correlationId
        );

        return ResponseEntity
                .status(status)
                .body(response);
    }
}
