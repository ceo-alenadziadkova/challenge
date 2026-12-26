package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import jakarta.validation.ConstraintValidatorContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ValidDateRangeValidatorTest {

    private final ValidDateRangeValidator validator = new ValidDateRangeValidator();
    private ConstraintValidatorContext context;

    @BeforeEach
    void setUp() {
        context = mock(ConstraintValidatorContext.class);
        ConstraintValidatorContext.ConstraintViolationBuilder builder =
                mock(ConstraintValidatorContext.ConstraintViolationBuilder.class);
        when(context.buildConstraintViolationWithTemplate(anyString())).thenReturn(builder);
    }

    @Test
    void shouldAcceptValidRangeAndSkipBlankDates() {
        SearchRequestDTO valid = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, TestData.AGES
        );
        SearchRequestDTO blankCheckIn = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.BLANK, TestData.CHECK_OUT_API, TestData.AGES
        );
        SearchRequestDTO blankCheckOut = new SearchRequestDTO(
                TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.BLANK, TestData.AGES
        );

        assertAll(
                () -> assertThat(validator.isValid(null, context)).isTrue(),
                () -> assertThat(validator.isValid(valid, context)).isTrue(),
                () -> assertThat(validator.isValid(blankCheckIn, context)).isTrue(),
                () -> assertThat(validator.isValid(blankCheckOut, context)).isTrue(),
                () -> assertThat(validator.isValid(
                        new SearchRequestDTO(TestData.HOTEL_ID, TestData.CHECK_OUT_API, TestData.CHECK_IN_API, TestData.AGES),
                        context
                )).isFalse(),
                () -> assertThat(validator.isValid(
                        new SearchRequestDTO(TestData.HOTEL_ID, TestData.INVALID_DATE_API, "02/03/2023", TestData.AGES),
                        context
                )).isFalse()
        );
    }
}
