package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;

import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class SearchRestMapper {

    public HotelSearch toDomain(SearchRequestDTO request) {
        return new HotelSearch(
                request.hotelId(),
                LocalDate.parse(request.checkIn(), RestApi.DATE_FORMAT),
                LocalDate.parse(request.checkOut(), RestApi.DATE_FORMAT),
                request.ages()
        );
    }

    public CountResponseDTO toResponse(SearchCount searchCount) {
        HotelSearch search = searchCount.search();
        SearchPayloadDTO payload = new SearchPayloadDTO(
                search.hotelId(),
                search.checkIn().format(RestApi.DATE_FORMAT),
                search.checkOut().format(RestApi.DATE_FORMAT),
                search.ages()
        );
        return new CountResponseDTO(searchCount.searchId().value(), payload, searchCount.count());
    }
}
