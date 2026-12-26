package com.alena.hotelsearch.infrastructure.adapter.in.kafka;

import com.alena.hotelsearch.application.port.in.SaveSearchUseCase;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SearchListener {

    private static final Logger log = LoggerFactory.getLogger(SearchListener.class);

    private final SaveSearchUseCase saveSearchUseCase;

    public SearchListener(SaveSearchUseCase saveSearchUseCase) {
        this.saveSearchUseCase = saveSearchUseCase;
    }

    @KafkaListener(topics = "${hotel-search.kafka.topic}", groupId = "${spring.kafka.consumer.group-id}")
    public void onMessage(SearchMessage message) {
        log.info("Persisting search {}", message.searchId());
        saveSearchUseCase.save(
                new SearchId(message.searchId()),
                new HotelSearch(message.hotelId(), message.checkIn(), message.checkOut(), message.ages())
        );
    }
}
