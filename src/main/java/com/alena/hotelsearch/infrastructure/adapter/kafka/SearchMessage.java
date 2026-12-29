package com.alena.hotelsearch.infrastructure.adapter.kafka;

import java.time.LocalDate;
import java.util.List;

public record SearchMessage(
        String searchId,
        String hotelId,
        LocalDate checkIn,
        LocalDate checkOut,
        List<Integer> ages
) {

    public SearchMessage {
        if (ages != null) {
            ages = List.copyOf(ages);
        }
    }
}
