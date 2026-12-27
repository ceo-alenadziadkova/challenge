package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class ValidDateRangeValidatorTest {

    private final ValidDateRangeValidator validator = new ValidDateRangeValidator();

    @Test
    void shouldSkipNullRequestAndBlankDates() {
        SearchRequestDTO blankCheckIn = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.BLANK, TestData.CHECK_OUT_API, TestData.AGES
        );
        SearchRequestDTO blankCheckOut = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.BLANK, TestData.AGES
        );
        SearchRequestDTO nullCheckIn = new SearchRequestDTO(
                TestData.HOTEL_ID, null, TestData.CHECK_OUT_API, TestData.AGES
        );
        SearchRequestDTO nullCheckOut = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.CHECK_IN_API, null, TestData.AGES
        );

        assertAll(
                () -> assertThat(validator.isValid(null, null)).isTrue(),
                () -> assertThat(validator.isValid(blankCheckIn, null)).isTrue(),
                () -> assertThat(validator.isValid(blankCheckOut, null)).isTrue(),
                () -> assertThat(validator.isValid(nullCheckIn, null)).isTrue(),
                () -> assertThat(validator.isValid(nullCheckOut, null)).isTrue()
        );
    }
}
