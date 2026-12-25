package com.alena.hotelsearch.application.port.out;

import com.alena.hotelsearch.domain.model.SearchId;

/**
 * Generates search identifiers without accessing the database.
 */
public interface SearchIdGenerator {

    SearchId generate();
}
