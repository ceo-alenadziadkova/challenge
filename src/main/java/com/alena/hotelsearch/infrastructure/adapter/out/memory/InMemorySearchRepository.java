package com.alena.hotelsearch.infrastructure.adapter.out.memory;

import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;


@Component
public class InMemorySearchRepository implements SearchRepository {

    private final ConcurrentMap<String, HotelSearch> searches = new ConcurrentHashMap<>();

    @Override
    public void save(SearchId searchId, HotelSearch search) {
        searches.put(searchId.value(), search);
    }

    @Override
    public Optional<HotelSearch> findById(SearchId searchId) {
        return Optional.ofNullable(searches.get(searchId.value()));
    }

    @Override
    public long countIdentical(HotelSearch search) {
        return searches.values().stream()
                .filter(search::equals)
                .count();
    }
}
