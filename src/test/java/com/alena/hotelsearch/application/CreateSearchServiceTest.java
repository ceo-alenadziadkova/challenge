package com.alena.hotelsearch.application;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.port.out.SearchEventPublisher;
import com.alena.hotelsearch.application.port.out.SearchIdGenerator;
import com.alena.hotelsearch.application.service.CreateSearchService;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CreateSearchServiceTest {

    @Mock
    private SearchIdGenerator searchIdGenerator;
    @Mock
    private SearchEventPublisher searchEventPublisher;

    @Test
    void shouldGenerateIdAndPublishSearch() {
        CreateSearchService service = new CreateSearchService(searchIdGenerator, searchEventPublisher);
        HotelSearch search = TestData.validSearch();
        SearchId searchId = TestData.searchId();
        when(searchIdGenerator.generate()).thenReturn(searchId);

        SearchId created = service.create(search);

        assertThat(created).isEqualTo(searchId);
        verify(searchEventPublisher).publish(searchId, search);
    }
}
