package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.model.SearchCount;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class SearchRestMapperTest {

    private final SearchRestMapper mapper = new SearchRestMapper();

    @Test
    void shouldMapRequestAndCountResponseUsingApiDateFormat() {
        SearchRequestDTO request = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, TestData.AGES
        );

        CountResponseDTO response = mapper.toResponse(
                new SearchCount(TestData.searchId(), mapper.toDomain(request), 4L)
        );

        assertAll(
                () -> assertThat(mapper.toDomain(request)).isEqualTo(TestData.validSearch()),
                () -> assertThat(response.search().checkIn()).isEqualTo(TestData.CHECK_IN_API),
                () -> assertThat(response.search().checkOut()).isEqualTo(TestData.CHECK_OUT_API),
                () -> assertThat(response.count()).isEqualTo(4L)
        );
    }
}
