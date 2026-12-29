package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

public record SearchPayloadDTO(
        @Schema(example = "1234aBc")
        String hotelId,
        @Schema(example = "29/12/2023")
        String checkIn,
        @Schema(example = "31/12/2023")
        String checkOut,
        @Schema(example = "[30, 29, 1, 3]")
        List<Integer> ages
) {

    public SearchPayloadDTO {
        ages = List.copyOf(ages);
    }
}
