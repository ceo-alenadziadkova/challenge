package com.alena.hotelsearch.infrastructure.adapter.out.id;

import com.alena.hotelsearch.application.port.out.SearchIdGenerator;
import com.alena.hotelsearch.domain.model.SearchId;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class UuidSearchIdGenerator implements SearchIdGenerator {

    @Override
    public SearchId generate() {
        return new SearchId(UUID.randomUUID().toString());
    }
}
