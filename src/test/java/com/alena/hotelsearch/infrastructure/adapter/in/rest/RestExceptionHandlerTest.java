package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class RestExceptionHandlerTest {

    private final RestExceptionHandler handler = new RestExceptionHandler();

    @Test
    void shouldUseFallbackMessageWhenExceptionHasNoText() {
        ProblemDetail blank = handler.handleInvalidSearch(new InvalidSearchException(TestData.BLANK));
        ProblemDetail missing = handler.handleInvalidSearch(new InvalidSearchException(null));

        assertAll(
                () -> assertThat(blank.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.value()),
                () -> assertThat(blank.getDetail()).isEqualTo(RestExceptionHandler.DETAIL_INVALID_REQUEST),
                () -> assertThat(missing.getDetail()).isEqualTo(RestExceptionHandler.DETAIL_INVALID_REQUEST)
        );
    }

    @Test
    void shouldMapNotFoundAndPublishFailures() {
        ProblemDetail notFound = handler.handleNotFound(new SearchNotFoundException(TestData.searchId()));
        ProblemDetail unavailable = handler.handlePublishFailure(
                new SearchPublishException("broker", new RuntimeException("broker"))
        );

        assertAll(
                () -> assertThat(notFound.getStatus()).isEqualTo(HttpStatus.NOT_FOUND.value()),
                () -> assertThat(unavailable.getStatus()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE.value()),
                () -> assertThat(unavailable.getDetail()).isEqualTo(RestExceptionHandler.DETAIL_PUBLISH_FAILED)
        );
    }
}
