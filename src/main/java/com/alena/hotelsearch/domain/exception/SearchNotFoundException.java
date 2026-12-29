package com.alena.hotelsearch.domain.exception;

import com.alena.hotelsearch.domain.model.SearchId;

public class SearchNotFoundException extends RuntimeException {

    public SearchNotFoundException(SearchId searchId) {
        super("Search not found: %s".formatted(searchId.value()));
    }
}
