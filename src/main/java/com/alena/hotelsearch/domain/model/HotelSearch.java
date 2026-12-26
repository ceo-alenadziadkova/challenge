package com.alena.hotelsearch.domain.model;

import com.alena.hotelsearch.domain.exception.InvalidSearchException;

import java.time.LocalDate;
import java.util.List;

public record HotelSearch(String hotelId, LocalDate checkIn, LocalDate checkOut, List<Integer> ages) {

    public static final int HOTEL_ID_MAX_LENGTH = 64;
    public static final int MIN_AGE = 0;
    public static final int MAX_AGE = 120;
    public static final int AGES_MAX_COUNT = 128;
    public static final String CHECK_IN_BEFORE_CHECK_OUT = "checkIn must be strictly before checkOut";

    public HotelSearch {
        hotelId = requireHotelId(hotelId);
        requireStay(checkIn, checkOut);
        ages = requireAges(ages);
    }

    private static String requireHotelId(String hotelId) {
        if (hotelId == null || hotelId.isBlank()) {
            throw new InvalidSearchException("hotelId must not be blank");
        }
        if (hotelId.length() > HOTEL_ID_MAX_LENGTH) {
            throw new InvalidSearchException("hotelId must be at most %d characters".formatted(HOTEL_ID_MAX_LENGTH));
        }
        return hotelId;
    }

    private static void requireStay(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null) {
            throw new InvalidSearchException("checkIn must not be null");
        }
        if (checkOut == null) {
            throw new InvalidSearchException("checkOut must not be null");
        }
        if (!checkIn.isBefore(checkOut)) {
            throw new InvalidSearchException(CHECK_IN_BEFORE_CHECK_OUT);
        }
    }

    private static List<Integer> requireAges(List<Integer> ages) {
        if (ages == null || ages.isEmpty()) {
            throw new InvalidSearchException("ages must not be empty");
        }
        if (ages.size() > AGES_MAX_COUNT) {
            throw new InvalidSearchException("ages must contain at most %d values".formatted(AGES_MAX_COUNT));
        }
        boolean invalidAge = ages.stream()
                .anyMatch(age -> age == null || age < MIN_AGE || age > MAX_AGE);
        if (invalidAge) {
            throw new InvalidSearchException("each age must be between %d and %d".formatted(MIN_AGE, MAX_AGE));
        }
        return List.copyOf(ages);
    }
}
