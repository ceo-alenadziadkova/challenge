package com.alena.hotelsearch.application.service;

import com.alena.hotelsearch.application.port.in.CountSearchUseCase;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;

public class CountSearchService implements CountSearchUseCase {

    private final SearchRepository searchRepository;

    public CountSearchService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @Override
    public SearchCount count(SearchId searchId) {
        HotelSearch search = searchRepository.findById(searchId)
                .orElseThrow(() -> new SearchNotFoundException(searchId));
        long count = searchRepository.countIdentical(search);
        return new SearchCount(searchId, search, count);
    }
}
