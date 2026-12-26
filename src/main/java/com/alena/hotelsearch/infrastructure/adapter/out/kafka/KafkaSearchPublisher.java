package com.alena.hotelsearch.infrastructure.adapter.out.kafka;

import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.application.port.out.SearchEventPublisher;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import com.alena.hotelsearch.infrastructure.config.HotelSearchKafkaProperties;
import com.alena.hotelsearch.infrastructure.config.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

@Component
public class KafkaSearchPublisher implements SearchEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaSearchPublisher.class);
    private static final String INTERRUPTED_PUBLISH = "Interrupted while publishing search %s";
    private static final String FAILED_PUBLISH = "Failed to publish search %s";

    private final KafkaTemplate<Object, Object> kafkaTemplate;
    private final HotelSearchKafkaProperties kafkaProperties;

    public KafkaSearchPublisher(
            @Qualifier(KafkaConfig.SEARCH_KAFKA_TEMPLATE) KafkaTemplate<Object, Object> kafkaTemplate,
            HotelSearchKafkaProperties kafkaProperties
    ) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
    }

    @Override
    public void publish(SearchId searchId, HotelSearch search) {
        SearchMessage message = new SearchMessage(
                searchId.value(),
                search.hotelId(),
                search.checkIn(),
                search.checkOut(),
                search.ages()
        );
        long deadlineNanos = System.nanoTime() + kafkaProperties.sendTimeout().toNanos();
        try {
            var sendFuture = kafkaTemplate.send(kafkaProperties.topic(), searchId.value(), message);
            long remainingNanos = deadlineNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                throw new TimeoutException("Publish deadline exceeded for search " + searchId.value());
            }
            sendFuture.get(remainingNanos, TimeUnit.NANOSECONDS);
            log.info("Published search {}", searchId.value());
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new SearchPublishException(INTERRUPTED_PUBLISH.formatted(searchId.value()), exception);
        } catch (Exception exception) {
            log.error("Failed to publish search {}", searchId.value(), exception);
            throw new SearchPublishException(FAILED_PUBLISH.formatted(searchId.value()), exception);
        }
    }
}
