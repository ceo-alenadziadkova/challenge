package com.alena.hotelsearch;

import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;

import java.time.LocalDate;
import java.util.List;

public final class TestData {

    public static final String SEARCH_ID = "11111111-1111-1111-1111-111111111111";
    public static final String HOTEL_ID = "1234aBc";
    public static final String HOTEL_ID_LOWER = "1234abc";
    public static final LocalDate CHECK_IN = LocalDate.of(2023, 12, 29);
    public static final LocalDate CHECK_OUT = LocalDate.of(2023, 12, 31);
    public static final String CHECK_IN_API = "29/12/2023";
    public static final String CHECK_OUT_API = "31/12/2023";
    public static final String INVALID_DATE_API = "31/02/2023";
    public static final List<Integer> AGES = List.of(30, 29, 1, 3);
    public static final List<Integer> AGES_OTHER_ORDER = List.of(3, 29, 30, 1);
    public static final String BLANK = " ";

    public static final String VALID_REQUEST = """
            {
              "hotelId": "%s",
              "checkIn": "%s",
              "checkOut": "%s",
              "ages": %s
            }
            """.formatted(HOTEL_ID, CHECK_IN_API, CHECK_OUT_API, AGES);

    private TestData() {
    }

    public static SearchId searchId() {
        return new SearchId(SEARCH_ID);
    }

    public static HotelSearch validSearch() {
        return new HotelSearch(HOTEL_ID, CHECK_IN, CHECK_OUT, AGES);
    }

    public static HotelSearch searchWithAges(List<Integer> ages) {
        return new HotelSearch(HOTEL_ID, CHECK_IN, CHECK_OUT, ages);
    }
}
