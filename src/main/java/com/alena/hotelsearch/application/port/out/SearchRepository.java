package com.alena.hotelsearch.application.port.out;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

import java.util.Optional;

/**
 * Persistence port for stored hotel searches.
 */
public interface SearchRepository {

    void save(SearchId searchId, HotelSearch search);

    Optional<HotelSearch> findById(SearchId searchId);

    long countIdentical(HotelSearch search);
}
