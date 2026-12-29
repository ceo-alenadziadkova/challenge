package com.alena.hotelsearch.domain.model;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

class SearchIdTest {

    @Test
    void shouldAcceptBoundaryValues() {
        SearchId searchId = new SearchId("a".repeat(SearchId.MAX_LENGTH));

        assertThat(searchId.value()).hasSize(SearchId.MAX_LENGTH);
    }

    @Test
    void shouldRejectInvalidSearchId() {
        assertAll(
                () -> assertThatThrownBy(() -> new SearchId(TestData.BLANK))
                        .isInstanceOf(InvalidSearchException.class)
                        .hasMessage("searchId must not be blank"),
                () -> assertThatThrownBy(() -> new SearchId(null))
                        .isInstanceOf(InvalidSearchException.class)
                        .hasMessage("searchId must not be blank"),
                () -> assertThatThrownBy(() -> new SearchId("a".repeat(SearchId.MAX_LENGTH + 1)))
                        .isInstanceOf(InvalidSearchException.class)
                        .hasMessage("searchId must be at most %d characters".formatted(SearchId.MAX_LENGTH))
        );
    }
}
