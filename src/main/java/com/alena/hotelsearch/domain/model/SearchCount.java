package com.alena.hotelsearch.domain.model;

import java.util.Objects;

public record SearchCount(SearchId searchId, HotelSearch search, long count) {

    public SearchCount {
        Objects.requireNonNull(searchId, "searchId must not be null");
        Objects.requireNonNull(search, "search must not be null");
        if (count < 1) {
            throw new IllegalArgumentException("count must include the requested search");
        }
    }
}
