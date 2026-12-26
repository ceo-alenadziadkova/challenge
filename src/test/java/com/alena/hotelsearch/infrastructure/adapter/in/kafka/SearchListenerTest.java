package com.alena.hotelsearch.infrastructure.adapter.in.kafka;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.port.in.SaveSearchUseCase;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SearchListenerTest {

    @Mock
    private SaveSearchUseCase saveSearchUseCase;

    @Test
    void shouldMapMessageAndCallSaveUseCase() {
        SearchListener listener = new SearchListener(saveSearchUseCase);
        SearchMessage message = new SearchMessage(
                TestData.SEARCH_ID,
                TestData.HOTEL_ID,
                TestData.CHECK_IN,
                TestData.CHECK_OUT,
                TestData.AGES
        );

        listener.onMessage(message);

        verify(saveSearchUseCase).save(TestData.searchId(), TestData.validSearch());
    }
}
