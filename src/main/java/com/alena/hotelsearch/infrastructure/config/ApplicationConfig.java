package com.alena.hotelsearch.infrastructure.config;

import com.alena.hotelsearch.application.port.out.SearchEventPublisher;
import com.alena.hotelsearch.application.port.out.SearchIdGenerator;
import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.application.service.CountSearchService;
import com.alena.hotelsearch.application.service.CreateSearchService;
import com.alena.hotelsearch.application.service.SaveSearchService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    CreateSearchService createSearchService(
            SearchIdGenerator searchIdGenerator,
            SearchEventPublisher searchEventPublisher
    ) {
        return new CreateSearchService(searchIdGenerator, searchEventPublisher);
    }

    @Bean
    SaveSearchService saveSearchService(SearchRepository searchRepository) {
        return new SaveSearchService(searchRepository);
    }

    @Bean
    CountSearchService countSearchService(SearchRepository searchRepository) {
        return new CountSearchService(searchRepository);
    }
}
