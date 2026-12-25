package com.alena.hotelsearch.application.service;

import com.alena.hotelsearch.application.port.in.CreateSearchUseCase;
import com.alena.hotelsearch.application.port.out.SearchEventPublisher;
import com.alena.hotelsearch.application.port.out.SearchIdGenerator;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

public class CreateSearchService implements CreateSearchUseCase {

    private final SearchIdGenerator searchIdGenerator;
    private final SearchEventPublisher searchEventPublisher;

    public CreateSearchService(SearchIdGenerator searchIdGenerator, SearchEventPublisher searchEventPublisher) {
        this.searchIdGenerator = searchIdGenerator;
        this.searchEventPublisher = searchEventPublisher;
    }

    @Override
    public SearchId create(HotelSearch search) {
        SearchId searchId = searchIdGenerator.generate();
        searchEventPublisher.publish(searchId, search);
        return searchId;
    }
}
