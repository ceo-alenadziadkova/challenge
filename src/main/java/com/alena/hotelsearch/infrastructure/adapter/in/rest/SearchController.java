package com.alena.hotelsearch.infrastructure.adapter.in.rest;

import com.alena.hotelsearch.application.port.in.CountSearchUseCase;
import com.alena.hotelsearch.application.port.in.CreateSearchUseCase;
import com.alena.hotelsearch.domain.model.SearchCount;
import com.alena.hotelsearch.domain.model.SearchId;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Hotel search")
public class SearchController {

    private final CreateSearchUseCase createSearchUseCase;
    private final CountSearchUseCase countSearchUseCase;
    private final SearchRestMapper searchRestMapper;

    public SearchController(
            CreateSearchUseCase createSearchUseCase,
            CountSearchUseCase countSearchUseCase,
            SearchRestMapper searchRestMapper
    ) {
        this.createSearchUseCase = createSearchUseCase;
        this.countSearchUseCase = countSearchUseCase;
        this.searchRestMapper = searchRestMapper;
    }

    @PostMapping(
            path = RestApi.SEARCH_PATH,
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(summary = "Create a hotel availability search")
    @ApiResponse(responseCode = "200", description = "Search accepted and published")
    @ApiResponse(responseCode = "400", description = "Invalid payload",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Search could not be published",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public SearchCreatedResponseDTO search(@Valid @RequestBody SearchRequestDTO request) {
        SearchId searchId = createSearchUseCase.create(searchRestMapper.toDomain(request));
        return new SearchCreatedResponseDTO(searchId.value());
    }

    @GetMapping(path = RestApi.COUNT_PATH, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Count identical searches for a given search id")
    @ApiResponse(responseCode = "200", description = "Search found")
    @ApiResponse(responseCode = "400", description = "Missing or blank searchId",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Unknown searchId, including the short window before the consumer persists it",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class))
    )
    @ApiResponse(responseCode = "503", description = "Search storage is unavailable",
            content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    public CountResponseDTO count(
            @RequestParam(RestApi.SEARCH_ID_PARAM)
            @NotBlank
            @Size(max = SearchId.MAX_LENGTH, message = "must be at most {max} characters")
            String searchId
    ) {
        SearchCount searchCount = countSearchUseCase.count(new SearchId(searchId));
        return searchRestMapper.toResponse(searchCount);
    }
}
