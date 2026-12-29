package com.alena.hotelsearch.infrastructure.adapter.out.id;

import com.alena.hotelsearch.domain.model.SearchId;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class UuidSearchIdGeneratorTest {

    @Test
    void shouldGenerateDistinctIdentifiers() {
        UuidSearchIdGenerator generator = new UuidSearchIdGenerator();

        SearchId first = generator.generate();
        SearchId second = generator.generate();

        assertThat(first.value()).isNotBlank().isNotEqualTo(second.value());
    }
}
