package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;

public final class RestApi {

    public static final String SEARCH_PATH = "/search";
    public static final String COUNT_PATH = "/count";
    public static final String SEARCH_ID_PARAM = "searchId";
    public static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);
    public static final String DATE_FORMAT_MESSAGE =
            "checkIn and checkOut must be real dates in dd/MM/yyyy";

    private RestApi() {
    }
}
