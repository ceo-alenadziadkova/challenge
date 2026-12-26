package com.alena.hotelsearch.infrastructure.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "hotel-search.kafka")
public record HotelSearchKafkaProperties(
        String topic,
        String dlt,
        int partitions,
        int replicas,
        Duration sendTimeout,
        Duration retryInterval,
        long retryAttempts
) {
}
