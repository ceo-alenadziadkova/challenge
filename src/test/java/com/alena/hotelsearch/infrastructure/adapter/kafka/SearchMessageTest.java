package com.alena.hotelsearch.infrastructure.adapter.kafka;

import com.alena.hotelsearch.TestData;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

class SearchMessageTest {

    @Test
    void shouldCopyAgesAndAllowNullAges() {
        List<Integer> mutableAges = new ArrayList<>(TestData.AGES);
        SearchMessage copied = new SearchMessage(
                TestData.SEARCH_ID, TestData.HOTEL_ID, TestData.CHECK_IN, TestData.CHECK_OUT, mutableAges
        );
        mutableAges.add(40);
        SearchMessage withoutAges = new SearchMessage(
                TestData.SEARCH_ID, TestData.HOTEL_ID, TestData.CHECK_IN, TestData.CHECK_OUT, null
        );

        assertAll(
                () -> assertThat(copied.ages()).containsExactlyElementsOf(TestData.AGES),
                () -> assertThatThrownBy(() -> copied.ages().add(8)).isInstanceOf(UnsupportedOperationException.class),
                () -> assertThat(withoutAges.ages()).isNull()
        );
    }
}
