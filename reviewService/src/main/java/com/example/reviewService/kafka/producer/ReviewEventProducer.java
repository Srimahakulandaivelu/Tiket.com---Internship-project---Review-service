package com.example.reviewService.kafka.producer;

import com.example.reviewService.kafka.event.ReviewCreatedEvent;
import com.example.reviewService.kafka.event.ReviewDeletedEvent;
import com.example.reviewService.kafka.event.ReviewUpdatedEvent;
import com.example.reviewService.kafka.model.EventEnvelope;
import com.example.reviewService.util.CorrelationIdUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReviewEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final CorrelationIdUtil correlationIdUtil;

    @Value("${app.kafka.topics.review-events}")
    private String reviewEventsTopic;


    public void publishCreated(
            ReviewCreatedEvent event
    ) {

        publish(
                event.reviewId(),
                "review.created",
                event
        );
    }


    public void publishUpdated(
            ReviewUpdatedEvent event
    ) {

        publish(
                event.reviewId(),
                "review.updated",
                event
        );
    }


    public void publishDeleted(
            ReviewDeletedEvent event
    ) {

        publish(
                event.reviewId(),
                "review.deleted",
                event
        );
    }


    private void publish(
            String key,
            String eventType,
            Object data
    ) {

        String correlationId =
                correlationIdUtil.getOrCreate();

        EventEnvelope<Object> envelope =
                new EventEnvelope<>(
                        UUID.randomUUID(),
                        eventType,
                        "v1",
                        Instant.now(),
                        "review-service",
                        correlationId,
                        data
                );

        log.info(
                "Publishing Kafka event eventType={}, eventId={}, correlationId={}",
                eventType,
                envelope.eventId(),
                correlationId
        );

        kafkaTemplate.send(
                reviewEventsTopic,
                key,
                envelope
        );
    }
}