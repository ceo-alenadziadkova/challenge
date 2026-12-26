package com.alena.hotelsearch.infrastructure.adapter.out.memory;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.model.SearchId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class InMemorySearchRepositoryTest {

    @Test
    void shouldStoreAndCountIdenticalSearches() {
        InMemorySearchRepository repository = new InMemorySearchRepository();
        SearchId firstId = TestData.searchId();
        SearchId secondId = new SearchId("22222222-2222-2222-2222-222222222222");

        repository.save(firstId, TestData.validSearch());
        repository.save(secondId, TestData.validSearch());
        repository.save(new SearchId("33333333-3333-3333-3333-333333333333"), TestData.searchWithAges(TestData.AGES_OTHER_ORDER));

        assertAll(
                () -> assertThat(repository.findById(firstId)).contains(TestData.validSearch()),
                () -> assertThat(repository.findById(new SearchId("missing"))).isEmpty(),
                () -> assertThat(repository.countIdentical(TestData.validSearch())).isEqualTo(2L),
                () -> assertThat(repository.countIdentical(TestData.searchWithAges(TestData.AGES_OTHER_ORDER))).isEqualTo(1L)
        );
    }
}
