package com.alena.hotelsearch.infrastructure.adapter.out.memory;

import com.alena.hotelsearch.application.port.out.SearchEventPublisher;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.springframework.stereotype.Component;


@Component
public class InMemorySearchEventPublisher implements SearchEventPublisher {

    private final SearchRepository searchRepository;

    public InMemorySearchEventPublisher(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @Override
    public void publish(SearchId searchId, HotelSearch search) {
        searchRepository.save(searchId, search);
    }
}
