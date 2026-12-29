package com.alena.hotelsearch.application.port.in;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

/**
 * Accepts a validated search, assigns an id and publishes it for persistence.
 */
public interface CreateSearchUseCase {

    SearchId create(HotelSearch search);
}
