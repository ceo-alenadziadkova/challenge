package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoField;

public final class RestApi {

    public static final String SEARCH_PATH = "/search";
    public static final String COUNT_PATH = "/count";
    public static final String SEARCH_ID_PARAM = "searchId";
    public static final DateTimeFormatter DATE_FORMAT = new DateTimeFormatterBuilder()
            .appendPattern("dd/MM/")
            .appendValue(ChronoField.YEAR, 4)
            .toFormatter()
            .withResolverStyle(ResolverStyle.STRICT);
    public static final String DATE_FORMAT_MESSAGE =
            "checkIn and checkOut must be real dates in dd/MM/yyyy";

    private RestApi() {
    }
}
