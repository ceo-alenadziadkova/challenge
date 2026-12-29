package com.alena.hotelsearch.domain.model;

import com.alena.hotelsearch.domain.exception.InvalidSearchException;

public record SearchId(String value) {

    public static final int MAX_LENGTH = 36;

    public SearchId {
        if (value == null || value.isBlank()) {
            throw new InvalidSearchException("searchId must not be blank");
        }
        if (value.length() > MAX_LENGTH) {
            throw new InvalidSearchException("searchId must be at most %d characters".formatted(MAX_LENGTH));
        }
    }
}
