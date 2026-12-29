package com.alena.hotelsearch.domain.model;

import com.alena.hotelsearch.TestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

class SearchCountTest {

    @Test
    void shouldAcceptBoundaryValues() {
        SearchCount searchCount = new SearchCount(TestData.searchId(), TestData.validSearch(), 1L);

        assertThat(searchCount.count()).isEqualTo(1L);
    }

    @Test
    void shouldRejectInvalidSearchCount() {
        assertAll(
                () -> assertThatThrownBy(() -> new SearchCount(TestData.searchId(), TestData.validSearch(), 0L))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessage("count must include the requested search"),
                () -> assertThatThrownBy(() -> new SearchCount(null, TestData.validSearch(), 1L))
                        .isInstanceOf(NullPointerException.class)
                        .hasMessage("searchId must not be null"),
                () -> assertThatThrownBy(() -> new SearchCount(TestData.searchId(), null, 1L))
                        .isInstanceOf(NullPointerException.class)
                        .hasMessage("search must not be null")
        );
    }
}
