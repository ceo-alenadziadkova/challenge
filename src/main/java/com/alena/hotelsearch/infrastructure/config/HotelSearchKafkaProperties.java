package com.alena.hotelsearch.infrastructure.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@Validated
@ConfigurationProperties(prefix = "hotel-search.kafka")
public record HotelSearchKafkaProperties(
        @NotBlank String topic,
        @NotBlank String dlt,
        @Positive int partitions,
        @Positive int replicas,
        @NotNull Duration sendTimeout,
        @NotNull Duration retryInitialInterval,
        @NotNull Duration retryMaxInterval,
        @NotNull Duration retryMaxElapsedTime
) {
}
