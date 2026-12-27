package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.application.port.in.CountSearchUseCase;
import com.alena.hotelsearch.application.port.in.CreateSearchUseCase;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;
import com.alena.hotelsearch.infrastructure.config.JacksonConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SearchController.class)
@Import({RestExceptionHandler.class, SearchRestMapper.class, JacksonConfig.class})
class SearchControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateSearchUseCase createSearchUseCase;

    @MockitoBean
    private CountSearchUseCase countSearchUseCase;

    @Test
    void shouldReturnSearchIdWhenRequestIsValid() throws Exception {
        when(createSearchUseCase.create(any())).thenReturn(TestData.searchId());

        postSearch(TestData.VALID_REQUEST)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").value(TestData.SEARCH_ID));

        ArgumentCaptor<HotelSearch> searchCaptor = ArgumentCaptor.forClass(HotelSearch.class);
        verify(createSearchUseCase).create(searchCaptor.capture());
        assertThat(searchCaptor.getValue()).isEqualTo(TestData.validSearch());
    }

    @ParameterizedTest
    @MethodSource("invalidPayloads")
    void shouldReturn400WhenRequestIsInvalid(String payload, String expectedDetail) throws Exception {
        postSearch(payload)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(expectedDetail));
    }

    @Test
    void shouldListValidationErrors() throws Exception {
        postSearch(TestData.request(
                TestData.HOTEL_ID, TestData.CHECK_OUT_API, TestData.CHECK_IN_API, TestData.AGES
        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(HotelSearch.CHECK_IN_BEFORE_CHECK_OUT));
    }

    @Test
    void shouldReturn400WhenDomainRejectsSearch() throws Exception {
        when(createSearchUseCase.create(any())).thenThrow(new InvalidSearchException("rejected"));

        postSearch(TestData.VALID_REQUEST)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("rejected"));
    }

    @Test
    void shouldRejectFractionalAndTextualAges() throws Exception {
        postSearch(TestData.request(List.of(30.9)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY));

        postSearch(TestData.request(List.of("\"30\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY));
    }

    @Test
    void shouldRejectNumericHotelId() throws Exception {
        postSearch("""
                {"hotelId":1234,"checkIn":"%s","checkOut":"%s","ages":[30]}
                """.formatted(TestData.CHECK_IN_API, TestData.CHECK_OUT_API))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY));
    }

    @Test
    void shouldReturnProblemDetailWhenContentTypeIsUnsupported() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.TEXT_PLAIN)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.status").value(HttpStatus.UNSUPPORTED_MEDIA_TYPE.value()));
    }

    @Test
    void shouldReturnProblemDetailWhenMethodIsUnsupported() throws Exception {
        mockMvc.perform(put(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.status").value(HttpStatus.METHOD_NOT_ALLOWED.value()));
    }

    @Test
    void shouldReturn503WhenPublishFails() throws Exception {
        when(createSearchUseCase.create(any()))
                .thenThrow(new SearchPublishException("broker down", new RuntimeException("broker down")));

        postSearch(TestData.VALID_REQUEST)
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_PUBLISH_FAILED))
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_PUBLISH_FAILED));
    }

    @Test
    void shouldReturnCountWhenSearchExists() throws Exception {
        when(countSearchUseCase.count(TestData.searchId()))
                .thenReturn(new SearchCount(TestData.searchId(), TestData.validSearch(), 3L));

        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.SEARCH_ID))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").value(TestData.SEARCH_ID))
                .andExpect(jsonPath("$.count").value(3))
                .andExpect(jsonPath("$.search.hotelId").value(TestData.HOTEL_ID))
                .andExpect(jsonPath("$.search.checkIn").value(TestData.CHECK_IN_API))
                .andExpect(jsonPath("$.search.checkOut").value(TestData.CHECK_OUT_API))
                .andExpect(jsonPath("$.search.ages[0]").value(TestData.AGES.getFirst()))
                .andExpect(jsonPath("$.search.ages[3]").value(TestData.AGES.getLast()));
    }

    @Test
    void shouldReturn503WhenStorageIsUnavailable() throws Exception {
        when(countSearchUseCase.count(any(SearchId.class)))
                .thenThrow(new DataAccessResourceFailureException("db down"));

        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.SEARCH_ID))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_STORAGE_UNAVAILABLE))
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_STORAGE_UNAVAILABLE));

        when(countSearchUseCase.count(any(SearchId.class)))
                .thenThrow(new CannotCreateTransactionException("db down"));

        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.SEARCH_ID))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_STORAGE_UNAVAILABLE));
    }

    @Test
    void shouldReturn404WhenSearchIsUnknown() throws Exception {
        when(countSearchUseCase.count(any(SearchId.class)))
                .thenThrow(new SearchNotFoundException(TestData.searchId()));

        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.SEARCH_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturn400WhenSearchIdIsMissing() throws Exception {
        mockMvc.perform(get(RestApi.COUNT_PATH))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").exists());
    }

    @Test
    void shouldReturn400WhenSearchIdIsBlank() throws Exception {
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.BLANK))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("searchId: must not be blank"));
    }

    @Test
    void shouldReturn400WhenSearchIdIsTooLong() throws Exception {
        mockMvc.perform(get(RestApi.COUNT_PATH)
                        .param(RestApi.SEARCH_ID_PARAM, "a".repeat(SearchId.MAX_LENGTH + 1)))
                .andExpect(status().isBadRequest());
    }

    static Stream<Arguments> invalidPayloads() {
        String tooLongHotelId = "a".repeat(HotelSearch.HOTEL_ID_MAX_LENGTH + 1);
        int validAge = TestData.AGES.getFirst();
        return Stream.of(
                Arguments.of(
                        "{}",
                        String.join(
                                "; ",
                                "ages: must not be empty",
                                "checkIn: must not be blank",
                                "checkOut: must not be blank",
                                "hotelId: must not be blank"
                        )
                ),
                Arguments.of(
                        TestData.request("", TestData.CHECK_IN_API, TestData.CHECK_OUT_API, List.of(validAge)),
                        "hotelId: must not be blank"
                ),
                Arguments.of(
                        TestData.request(
                                tooLongHotelId, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, List.of(validAge)
                        ),
                        "hotelId: must be at most %d characters".formatted(HotelSearch.HOTEL_ID_MAX_LENGTH)
                ),
                Arguments.of(
                        TestData.request(
                                TestData.HOTEL_ID, TestData.INVALID_DATE_API, TestData.CHECK_OUT_API, List.of(validAge)
                        ),
                        RestApi.DATE_FORMAT_MESSAGE
                ),
                Arguments.of(
                        TestData.request(TestData.HOTEL_ID, TestData.CHECK_IN_API, "29/12/+10000", List.of(validAge)),
                        RestApi.DATE_FORMAT_MESSAGE
                ),
                Arguments.of(
                        TestData.request(
                                TestData.HOTEL_ID, TestData.CHECK_OUT_API, TestData.CHECK_IN_API, List.of(validAge)
                        ),
                        HotelSearch.CHECK_IN_BEFORE_CHECK_OUT
                ),
                Arguments.of(
                        TestData.request(
                                TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_IN_API, List.of(validAge)
                        ),
                        HotelSearch.CHECK_IN_BEFORE_CHECK_OUT
                ),
                Arguments.of(TestData.request(List.of()), "ages: must not be empty"),
                Arguments.of(
                        TestData.request(List.of(HotelSearch.MIN_AGE - 1)),
                        "ages[0]: must be greater than or equal to %d".formatted(HotelSearch.MIN_AGE)
                ),
                Arguments.of(
                        TestData.request(List.of(HotelSearch.MAX_AGE + 1)),
                        "ages[0]: must be less than or equal to %d".formatted(HotelSearch.MAX_AGE)
                ),
                Arguments.of(TestData.request(Collections.singletonList(null)), "ages[0]: must not be null"),
                Arguments.of(
                        TestData.request(Collections.nCopies(HotelSearch.AGES_MAX_COUNT + 1, HotelSearch.MAX_AGE)),
                        "ages: must contain at most %d values".formatted(HotelSearch.AGES_MAX_COUNT)
                ),
                Arguments.of(
                        """
                        {"hotelId":"%s","checkIn":"%s","checkOut":"%s","ages":[%d],"extra":true}
                        """.formatted(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, validAge),
                        RestExceptionHandler.DETAIL_UNREADABLE_BODY
                ),
                Arguments.of("not-json", RestExceptionHandler.DETAIL_UNREADABLE_BODY)
        );
    }

    private ResultActions postSearch(String payload) throws Exception {
        return mockMvc.perform(post(RestApi.SEARCH_PATH)
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload));
    }
}
