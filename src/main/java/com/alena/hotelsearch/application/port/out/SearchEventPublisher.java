package com.alena.hotelsearch.application.port.out;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

/**
 * Publishes a search so a consumer can persist it asynchronously.
 */
public interface SearchEventPublisher {

    void publish(SearchId searchId, HotelSearch search);
}
