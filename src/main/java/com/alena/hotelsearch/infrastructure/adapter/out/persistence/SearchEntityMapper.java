package com.alena.hotelsearch.infrastructure.adapter.out.persistence;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class SearchEntityMapper {

    static final String AGES_SEPARATOR = ",";

    public HotelSearchEntity toEntity(SearchId searchId, HotelSearch search) {
        return new HotelSearchEntity(
                searchId.value(),
                search.hotelId(),
                search.checkIn(),
                search.checkOut(),
                serializeAges(search.ages())
        );
    }

    public HotelSearch toDomain(HotelSearchEntity entity) {
        return new HotelSearch(
                entity.getHotelId(),
                entity.getCheckIn(),
                entity.getCheckOut(),
                deserializeAges(entity.getAges())
        );
    }

    String serializeAges(List<Integer> ages) {
        return ages.stream().map(String::valueOf).collect(Collectors.joining(AGES_SEPARATOR));
    }

    private List<Integer> deserializeAges(String ages) {
        return Arrays.stream(ages.split(AGES_SEPARATOR))
                .map(Integer::valueOf)
                .toList();
    }
}
