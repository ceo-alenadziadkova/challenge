package com.alena.hotelsearch.application.port.in;

import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;

/**
 * Loads a stored search and counts identical searches, including the requested one.
 */
public interface CountSearchUseCase {

    SearchCount count(SearchId searchId);
}
