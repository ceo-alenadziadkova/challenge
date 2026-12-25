package com.alena.hotelsearch.domain.exception;

import com.alena.hotelsearch.domain.model.SearchId;

public class SearchNotFoundException extends RuntimeException {

    private static final String MESSAGE = "Search not found: %s";

    public SearchNotFoundException(SearchId searchId) {
        super(MESSAGE.formatted(searchId.value()));
    }
}
