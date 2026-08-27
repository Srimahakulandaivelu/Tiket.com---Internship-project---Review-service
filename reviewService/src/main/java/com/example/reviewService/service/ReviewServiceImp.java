package com.example.reviewService.service;

import com.example.reviewService.dto.request.ReviewCreateRequest;
import com.example.reviewService.dto.request.ReviewUpdateRequest;
import com.example.reviewService.dto.response.ReviewListResponse;
import com.example.reviewService.dto.response.ReviewResponse;
import com.example.reviewService.dto.response.ReviewSummaryResponse;
import com.example.reviewService.entity.Review;
import com.example.reviewService.entity.ReviewStatus;
import com.example.reviewService.exception.DuplicatedReviewException;
import com.example.reviewService.exception.ReviewNotFoundException;
import com.example.reviewService.kafka.event.ReviewCreatedEvent;
import com.example.reviewService.kafka.event.ReviewDeletedEvent;
import com.example.reviewService.kafka.event.ReviewUpdatedEvent;
import com.example.reviewService.kafka.producer.ReviewEventProducer;
import com.example.reviewService.mapper.ReviewMapper;
import com.example.reviewService.repository.ReviewRepository;
import com.example.reviewService.util.ApiResponse;
import com.example.reviewService.util.CorrelationIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReviewServiceImp
        implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final ReviewMapper reviewMapper;
    private final ReviewEventProducer eventProducer;
    private final CorrelationIdUtil correlationIdUtil;


    // ============================================================
    // CREATE REVIEW
    // ============================================================

    @Override
    @Transactional
    public ApiResponse<ReviewResponse> createReview(
            ReviewCreateRequest request
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();

        log.info(
                "Creating review userId={}, variantId={}, merchantId={}, correlationId={}",
                request.userId(),
                request.variantId(),
                request.merchantId(),
                correlationId
        );


        boolean exists =
                reviewRepository
                        .existsByUserIdAndVariantIdAndMerchantId(
                                request.userId(),
                                request.variantId(),
                                request.merchantId()
                        );

        if (exists) {
            throw new DuplicatedReviewException();
        }


        Review review =
                reviewMapper.toEntity(request);


        // saveAndFlush so aggregate query sees this review
        Review savedReview =
                reviewRepository.saveAndFlush(
                        review
                );


        ReviewAggregate aggregate =
                calculateReviewAggregate(
                        savedReview.getVariantId(),
                        savedReview.getMerchantId()
                );


        ReviewCreatedEvent event =
                new ReviewCreatedEvent(
                        savedReview.getReviewId(),
                        savedReview.getMerchantId(),
                        savedReview.getVariantId(),
                        aggregate.averageRating(),
                        aggregate.reviewCount()
                );


        eventProducer.publishCreated(
                event
        );


        log.info(
                "Review created reviewId={}, averageRating={}, reviewCount={}, correlationId={}",
                savedReview.getReviewId(),
                aggregate.averageRating(),
                aggregate.reviewCount(),
                correlationId
        );


        return ApiResponse.success(
                "REVIEW_CREATED",
                "Review created successfully",
                reviewMapper.toResponse(savedReview),
                correlationId
        );
    }


    // ============================================================
    // UPDATE REVIEW
    // ============================================================

    @Override
    @Transactional
    public ApiResponse<ReviewResponse> updateReview(
            String userId,
            String merchantId,
            String variantId,
            ReviewUpdateRequest request
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();


        Review review =
                reviewRepository
                        .findByUserIdAndMerchantIdAndVariantIdAndStatus(
                                userId,
                                merchantId,
                                variantId,
                                ReviewStatus.ACTIVE
                        )
                        .orElseThrow(
                                () -> new ReviewNotFoundException(
                                        "Review not found for userId="
                                                + userId
                                                + ", merchantId="
                                                + merchantId
                                                + ", variantId="
                                                + variantId
                                )
                        );


        review.setRating(
                request.rating()
        );

        review.setReviewText(
                request.reviewText()
        );


        Review updatedReview =
                reviewRepository.saveAndFlush(
                        review
                );


        ReviewAggregate aggregate =
                calculateReviewAggregate(
                        updatedReview.getVariantId(),
                        updatedReview.getMerchantId()
                );


        ReviewUpdatedEvent event =
                new ReviewUpdatedEvent(
                        updatedReview.getReviewId(),
                        updatedReview.getMerchantId(),
                        updatedReview.getVariantId(),
                        aggregate.averageRating(),
                        aggregate.reviewCount()
                );


        eventProducer.publishUpdated(
                event
        );


        log.info(
                "Review updated reviewId={}, merchantId={}, variantId={}, averageRating={}, reviewCount={}, correlationId={}",
                updatedReview.getReviewId(),
                merchantId,
                variantId,
                aggregate.averageRating(),
                aggregate.reviewCount(),
                correlationId
        );


        return ApiResponse.success(
                "REVIEW_UPDATED",
                "Review updated successfully",
                reviewMapper.toResponse(updatedReview),
                correlationId
        );
    }


    // ============================================================
    // DELETE REVIEW
    // ============================================================

    @Override
    @Transactional
    public ApiResponse<ReviewResponse> deleteReview(
            String reviewId,
            String userId
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();


        Review review =
                reviewRepository
                        .findByReviewIdAndUserId(
                                reviewId,
                                userId
                        )
                        .orElseThrow(
                                () ->
                                        new ReviewNotFoundException(
                                                reviewId
                                        )
                        );


        review.setStatus(
                ReviewStatus.REMOVED
        );


        Review deletedReview =
                reviewRepository.saveAndFlush(
                        review
                );


        // recalculates using ACTIVE reviews only
        ReviewAggregate aggregate =
                calculateReviewAggregate(
                        deletedReview.getVariantId(),
                        deletedReview.getMerchantId()
                );


        ReviewDeletedEvent event =
                new ReviewDeletedEvent(
                        deletedReview.getReviewId(),
                        deletedReview.getMerchantId(),
                        deletedReview.getVariantId(),
                        aggregate.averageRating(),
                        aggregate.reviewCount()
                );


        eventProducer.publishDeleted(
                event
        );


        log.info(
                "Review deleted reviewId={}, averageRating={}, reviewCount={}, correlationId={}",
                reviewId,
                aggregate.averageRating(),
                aggregate.reviewCount(),
                correlationId
        );


        return ApiResponse.success(
                "REVIEW_DELETED",
                "Review removed successfully",
                reviewMapper.toResponse(
                        deletedReview
                ),
                correlationId
        );
    }


    // ============================================================
    // GET REVIEWS BY VARIANT
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ReviewListResponse>
    getReviewsByVariant(
            String variantId,
            String merchantId,
            Pageable pageable
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();


        Page<Review> page;

        if (merchantId != null) {

            page =
                    reviewRepository
                            .findByVariantIdAndMerchantIdAndStatus(
                                    variantId,
                                    merchantId,
                                    ReviewStatus.ACTIVE,
                                    pageable
                            );

        } else {

            page =
                    reviewRepository
                            .findByVariantIdAndStatus(
                                    variantId,
                                    ReviewStatus.ACTIVE,
                                    pageable
                            );
        }


        double averageRating =
                page.getContent()
                        .stream()
                        .mapToInt(
                                Review::getRating
                        )
                        .average()
                        .orElse(0.0);


        ReviewListResponse data =
                new ReviewListResponse(
                        page.getContent()
                                .stream()
                                .map(
                                        reviewMapper::toResponse
                                )
                                .toList(),

                        page.getTotalElements(),

                        averageRating
                );


        return ApiResponse.success(
                "REVIEWS_FETCHED",
                "Reviews fetched successfully",
                data,
                correlationId
        );
    }


    // ============================================================
    // GET REVIEWS BY USER
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ReviewListResponse>
    getReviewsByUser(
            String userId,
            Pageable pageable
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();


        Page<Review> page =
                reviewRepository
                        .findByUserIdAndStatus(
                                userId,
                                ReviewStatus.ACTIVE,
                                pageable
                        );


        ReviewListResponse data =
                new ReviewListResponse(
                        page.getContent()
                                .stream()
                                .map(
                                        reviewMapper::toResponse
                                )
                                .toList(),

                        page.getTotalElements(),

                        0.0
                );


        return ApiResponse.success(
                "USER_REVIEWS_FETCHED",
                "User reviews fetched successfully",
                data,
                correlationId
        );
    }


    // ============================================================
    // GET RATING SUMMARY
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ReviewSummaryResponse>
    getRatingSummary(
            String variantId,
            String merchantId
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();


        ReviewAggregate aggregate =
                calculateReviewAggregate(
                        variantId,
                        merchantId
                );


        ReviewSummaryResponse data =
                new ReviewSummaryResponse(
                        variantId,
                        merchantId,
                        aggregate.averageRating()
                                .doubleValue(),
                        aggregate.reviewCount()
                );


        return ApiResponse.success(
                "RATING_SUMMARY_FETCHED",
                "Rating summary fetched successfully",
                data,
                correlationId
        );
    }


    // ============================================================
    // GET SINGLE REVIEW
    // ============================================================

    @Override
    @Transactional(readOnly = true)
    public ApiResponse<ReviewResponse> getReview(
            String userId,
            String merchantId,
            String variantId
    ) {

        log.info(
                "Fetching review userId={}, merchantId={}, variantId={}",
                userId,
                merchantId,
                variantId
        );


        Review review =
                reviewRepository
                        .findByUserIdAndMerchantIdAndVariantIdAndStatus(
                                userId,
                                merchantId,
                                variantId,
                                ReviewStatus.ACTIVE
                        )
                        .orElseThrow(
                                () ->
                                        new ReviewNotFoundException(
                                                "Review not found"
                                        )
                        );


        ReviewResponse response =
                mapToResponse(
                        review
                );


        return ApiResponse.success(
                "REVIEW_FETCHED",
                "Review fetched successfully",
                response,
                correlationIdUtil.getOrCreate()
        );
    }


    // ============================================================
    // REVIEW AGGREGATE
    // ============================================================

    private ReviewAggregate calculateReviewAggregate(
            String variantId,
            String merchantId
    ) {

        Double average =
                reviewRepository.findAverageRating(
                        variantId,
                        merchantId,
                        ReviewStatus.ACTIVE
                );


        long count =
                reviewRepository
                        .countByVariantIdAndMerchantIdAndStatus(
                                variantId,
                                merchantId,
                                ReviewStatus.ACTIVE
                        );


        BigDecimal averageRating =
                BigDecimal.valueOf(
                        average != null
                                ? average
                                : 0.0
                );


        return new ReviewAggregate(
                averageRating,
                Math.toIntExact(count)
        );
    }


    private record ReviewAggregate(
            BigDecimal averageRating,
            Integer reviewCount
    ) {
    }


    // ============================================================
    // MAP RESPONSE
    // ============================================================

    private ReviewResponse mapToResponse(
            Review review
    ) {

        return new ReviewResponse(
                review.getReviewId(),
                review.getUserId(),
                review.getVariantId(),
                review.getMerchantId(),
                review.getRating(),
                review.getReviewText(),
                review.getStatus(),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}