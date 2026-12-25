package com.alena.hotelsearch.application.port.in;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

/**
 * Persists a consumed search. Repeated delivery of the same id must stay idempotent.
 */
public interface SaveSearchUseCase {

    void save(SearchId searchId, HotelSearch search);
}
