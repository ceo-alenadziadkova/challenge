package com.alena.hotelsearch.application;

import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.application.service.SaveSearchService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class SaveSearchServiceTest {

    @Mock
    private SearchRepository searchRepository;

    @Test
    void shouldDelegateSaveToRepository() {
        SaveSearchService service = new SaveSearchService(searchRepository);

        service.save(TestData.searchId(), TestData.validSearch());

        verify(searchRepository).save(TestData.searchId(), TestData.validSearch());
    }
}
