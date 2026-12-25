package com.alena.hotelsearch.application.service;

import com.alena.hotelsearch.application.port.in.SaveSearchUseCase;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

public class SaveSearchService implements SaveSearchUseCase {

    private final SearchRepository searchRepository;

    public SaveSearchService(SearchRepository searchRepository) {
        this.searchRepository = searchRepository;
    }

    @Override
    public void save(SearchId searchId, HotelSearch search) {
        searchRepository.save(searchId, search);
    }
}
