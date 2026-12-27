package com.alena.hotelsearch.application;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.application.service.CountSearchService;
import com.alena.hotelsearch.domain.exception.SearchNotFoundException;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchCount;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CountSearchServiceTest {

    @Mock
    private SearchRepository searchRepository;

    private CountSearchService service;

    @BeforeEach
    void setUp() {
        service = new CountSearchService(searchRepository);
    }

    @Test
    void shouldReturnCountWhenSearchExists() {
        HotelSearch search = TestData.validSearch();
        when(searchRepository.findById(TestData.searchId())).thenReturn(Optional.of(search));
        when(searchRepository.countIdentical(search)).thenReturn(3L);

        SearchCount result = service.count(TestData.searchId());

        assertAll(
                () -> assertThat(result.searchId()).isEqualTo(TestData.searchId()),
                () -> assertThat(result.search()).isEqualTo(search),
                () -> assertThat(result.count()).isEqualTo(3L)
        );
    }

    @Test
    void shouldFailWhenSearchDoesNotExist() {
        when(searchRepository.findById(TestData.searchId())).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.count(TestData.searchId()))
                .isInstanceOf(SearchNotFoundException.class);
    }
}
