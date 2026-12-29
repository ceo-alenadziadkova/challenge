package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import io.swagger.v3.oas.annotations.media.Schema;

public record CountResponseDTO(
        @Schema(example = "3f1c0b8e-6a21-4d2f-9c3a-1b7e5d9a0c44")
        String searchId,
        SearchPayloadDTO search,
        @Schema(example = "100")
        long count
) {
}
