package com.alena.hotelsearch.infrastructure.adapter.out.persistence;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.model.HotelSearch;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class SearchEntityMapperTest {

    private final SearchEntityMapper mapper = new SearchEntityMapper();

    @Test
    void shouldRoundTripDomainSearchAndPreserveAgeOrder() {
        HotelSearchEntity entity = mapper.toEntity(TestData.searchId(), TestData.validSearch());
        HotelSearch restored = mapper.toDomain(entity);

        assertAll(
                () -> assertThat(entity.getSearchId()).isEqualTo(TestData.SEARCH_ID),
                () -> assertThat(entity.getAges()).isEqualTo(TestData.AGES_SERIALIZED),
                () -> assertThat(restored).isEqualTo(TestData.validSearch())
        );
    }
}
