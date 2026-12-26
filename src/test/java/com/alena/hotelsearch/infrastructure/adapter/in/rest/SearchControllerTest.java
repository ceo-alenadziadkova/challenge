package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.exception.SearchPublishException;
import com.alena.hotelsearch.application.port.in.CountSearchUseCase;
import com.alena.hotelsearch.application.port.in.CreateSearchUseCase;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;
import com.alena.hotelsearch.infrastructure.config.JacksonConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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

        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").value(TestData.SEARCH_ID));

        ArgumentCaptor<HotelSearch> searchCaptor = ArgumentCaptor.forClass(HotelSearch.class);
        verify(createSearchUseCase).create(searchCaptor.capture());
        assertThat(searchCaptor.getValue()).isEqualTo(TestData.validSearch());
    }

    @ParameterizedTest
    @MethodSource("invalidPayloads")
    void shouldReturn400WhenRequestIsInvalid(String payload) throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").exists())
                .andExpect(jsonPath("$.detail").exists());
    }

    @Test
    void shouldNameMissingFieldsWhenBodyIsEmpty() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_VALIDATION_FAILED))
                .andExpect(jsonPath("$.detail").value(
                        "ages: must not be empty; checkIn: must not be blank; checkOut: must not be blank; hotelId: must not be blank"))
                .andExpect(jsonPath("$.errors[0]").value("ages: must not be empty"))
                .andExpect(jsonPath("$.errors[3]").value("hotelId: must not be blank"));
    }

    @Test
    void shouldHideInternalTypeWhenJsonHasUnknownField() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hotelId":"%s","checkIn":"%s","checkOut":"%s","ages":[30],"extra":true}
                                """.formatted(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY))
                .andExpect(jsonPath("$.detail").value(not(containsString("SearchRequestDTO"))));
    }

    @Test
    void shouldRejectNullAgeWithoutLeakingExceptionType() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[null]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(containsString("ages")))
                .andExpect(jsonPath("$.detail").value(not(containsString("NullPointerException"))));
    }

    @Test
    void shouldRejectFractionalAndTextualAges() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[30.9]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY));

        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[\"30\"]")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value(RestExceptionHandler.DETAIL_UNREADABLE_BODY));
    }

    @Test
    void shouldRejectNumericHotelId() throws Exception {
        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"hotelId":1234,"checkIn":"%s","checkOut":"%s","ages":[30]}
                                """.formatted(TestData.CHECK_IN_API, TestData.CHECK_OUT_API)))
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

        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_PUBLISH_FAILED));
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

    static Stream<String> invalidPayloads() {
        String tooLongHotelId = "a".repeat(HotelSearch.HOTEL_ID_MAX_LENGTH + 1);
        int validAge = TestData.AGES.getFirst();
        return Stream.of(
                "{}",
                payload("", TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[" + validAge + "]"),
                payload(tooLongHotelId, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[" + validAge + "]"),
                payload(TestData.HOTEL_ID, TestData.INVALID_DATE_API, "02/03/2023", "[" + validAge + "]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_OUT_API, TestData.CHECK_IN_API, "[" + validAge + "]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_IN_API, "[" + validAge + "]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API,
                        "[" + (HotelSearch.MIN_AGE - 1) + "]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API,
                        "[" + (HotelSearch.MAX_AGE + 1) + "]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, "[null]"),
                payload(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API,
                        "[" + (HotelSearch.MAX_AGE + ", ").repeat(HotelSearch.AGES_MAX_COUNT) + HotelSearch.MAX_AGE + "]"),
                """
                {"hotelId":"%s","checkIn":"%s","checkOut":"%s","ages":[%d],"extra":true}
                """.formatted(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, validAge),
                "not-json"
        );
    }

    private static String payload(String hotelId, String checkIn, String checkOut, String agesJson) {
        return """
                {"hotelId":"%s","checkIn":"%s","checkOut":"%s","ages":%s}
                """.formatted(hotelId, checkIn, checkOut, agesJson);
    }
}
