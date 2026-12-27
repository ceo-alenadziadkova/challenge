package com.alena.hotelsearch.domain;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.exception.InvalidSearchException;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;

class HotelSearchTest {

    @Test
    void shouldKeepAgesImmutable() {
        List<Integer> mutableAges = new ArrayList<>(TestData.AGES);
        HotelSearch search = TestData.searchWithAges(mutableAges);
        mutableAges.add(40);

        assertAll(
                () -> assertThat(search.ages()).containsExactlyElementsOf(TestData.AGES),
                () -> assertThatThrownBy(() -> search.ages().add(8)).isInstanceOf(UnsupportedOperationException.class)
        );
    }

    @Test
    void shouldTreatSearchesAsEqualOnlyWhenHotelDatesAndAgeOrderMatch() {
        HotelSearch original = TestData.validSearch();
        HotelSearch same = TestData.validSearch();
        HotelSearch permuted = TestData.searchWithAges(TestData.AGES_OTHER_ORDER);
        HotelSearch lowerHotelId = new HotelSearch(
                TestData.HOTEL_ID_LOWER,
                TestData.CHECK_IN,
                TestData.CHECK_OUT,
                TestData.AGES
        );

        assertAll(
                () -> assertThat(original).isEqualTo(same),
                () -> assertThat(original).isNotEqualTo(permuted),
                () -> assertThat(original).isNotEqualTo(lowerHotelId)
        );
    }

    @Test
    void shouldAcceptBoundaryValues() {
        HotelSearch search = new HotelSearch(
                "a".repeat(HotelSearch.HOTEL_ID_MAX_LENGTH),
                TestData.CHECK_IN,
                TestData.CHECK_OUT,
                List.of(HotelSearch.MIN_AGE, HotelSearch.MAX_AGE)
        );
        SearchId searchId = new SearchId("a".repeat(SearchId.MAX_LENGTH));
        List<Integer> maxAges = Collections.nCopies(HotelSearch.AGES_MAX_COUNT, HotelSearch.MAX_AGE);

        assertAll(
                () -> assertThat(search.hotelId()).hasSize(HotelSearch.HOTEL_ID_MAX_LENGTH),
                () -> assertThat(search.ages()).containsExactly(HotelSearch.MIN_AGE, HotelSearch.MAX_AGE),
                () -> assertThat(searchId.value()).hasSize(SearchId.MAX_LENGTH),
                () -> assertThat(TestData.searchWithAges(maxAges).ages()).hasSize(HotelSearch.AGES_MAX_COUNT)
        );
    }

    @ParameterizedTest
    @MethodSource("invalidSearches")
    void shouldRejectInvalidSearch(
            String hotelId,
            LocalDate checkIn,
            LocalDate checkOut,
            List<Integer> ages,
            String expectedMessage
    ) {
        assertThatThrownBy(() -> new HotelSearch(hotelId, checkIn, checkOut, ages))
                .isInstanceOf(InvalidSearchException.class)
                .hasMessage(expectedMessage);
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

    static Stream<Arguments> invalidSearches() {
        return Stream.of(
                Arguments.of(null, TestData.CHECK_IN, TestData.CHECK_OUT, TestData.AGES, "hotelId must not be blank"),
                Arguments.of(TestData.HOTEL_ID, null, TestData.CHECK_OUT, TestData.AGES, "checkIn must not be null"),
                Arguments.of(TestData.HOTEL_ID, TestData.CHECK_IN, null, TestData.AGES, "checkOut must not be null"),
                Arguments.of(TestData.BLANK, TestData.CHECK_IN, TestData.CHECK_OUT, TestData.AGES, "hotelId must not be blank"),
                Arguments.of(
                        "a".repeat(HotelSearch.HOTEL_ID_MAX_LENGTH + 1),
                        TestData.CHECK_IN,
                        TestData.CHECK_OUT,
                        TestData.AGES,
                        "hotelId must be at most %d characters".formatted(HotelSearch.HOTEL_ID_MAX_LENGTH)
                ),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_OUT,
                        TestData.CHECK_IN,
                        TestData.AGES,
                        "checkIn must be strictly before checkOut"
                ),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_IN,
                        TestData.CHECK_IN,
                        TestData.AGES,
                        "checkIn must be strictly before checkOut"
                ),
                Arguments.of(TestData.HOTEL_ID, TestData.CHECK_IN, TestData.CHECK_OUT, List.of(), "ages must not be empty"),
                Arguments.of(TestData.HOTEL_ID, TestData.CHECK_IN, TestData.CHECK_OUT, null, "ages must not be empty"),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_IN,
                        TestData.CHECK_OUT,
                        listWithNullAge(),
                        "each age must be between %d and %d".formatted(HotelSearch.MIN_AGE, HotelSearch.MAX_AGE)
                ),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_IN,
                        TestData.CHECK_OUT,
                        List.of(HotelSearch.MIN_AGE - 1),
                        "each age must be between %d and %d".formatted(HotelSearch.MIN_AGE, HotelSearch.MAX_AGE)
                ),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_IN,
                        TestData.CHECK_OUT,
                        List.of(HotelSearch.MAX_AGE + 1),
                        "each age must be between %d and %d".formatted(HotelSearch.MIN_AGE, HotelSearch.MAX_AGE)
                ),
                Arguments.of(
                        TestData.HOTEL_ID,
                        TestData.CHECK_IN,
                        TestData.CHECK_OUT,
                        Collections.nCopies(HotelSearch.AGES_MAX_COUNT + 1, HotelSearch.MAX_AGE),
                        "ages must contain at most %d values".formatted(HotelSearch.AGES_MAX_COUNT)
                )
        );
    }

    private static List<Integer> listWithNullAge() {
        List<Integer> ages = new ArrayList<>();
        ages.add(null);
        return ages;
    }
}
