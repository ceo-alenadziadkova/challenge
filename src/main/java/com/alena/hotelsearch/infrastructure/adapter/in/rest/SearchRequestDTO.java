package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.domain.model.HotelSearch;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@ValidDateRange
@Schema(description = "Hotel availability search request")
public record SearchRequestDTO(
        @NotBlank
        @Size(max = HotelSearch.HOTEL_ID_MAX_LENGTH, message = "must be at most {max} characters")
        @Schema(example = "1234aBc")
        String hotelId,

        @NotBlank
        @Schema(example = "29/12/2023", description = "Check-in date in " + RestApi.API_DATE_PATTERN)
        String checkIn,

        @NotBlank
        @Schema(example = "31/12/2023", description = "Check-out date in " + RestApi.API_DATE_PATTERN + ", strictly after check-in")
        String checkOut,

        @NotEmpty
        @Size(max = HotelSearch.AGES_MAX_COUNT, message = "must contain at most {max} values")
        @Schema(example = "[30, 29, 1, 3]")
        List<@NotNull @Min(HotelSearch.MIN_AGE) @Max(HotelSearch.MAX_AGE) Integer> ages
) {

    public SearchRequestDTO {
        ages = copyAges(ages);
    }

    private static List<Integer> copyAges(List<Integer> ages) {
        if (ages == null) {
            return null;
        }
        return Collections.unmodifiableList(new ArrayList<>(ages));
    }
}
