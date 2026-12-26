package com.alena.hotelsearch.infrastructure.adapter.out.persistence;

import com.alena.hotelsearch.application.port.out.SearchRepository;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
public class OracleSearchRepository implements SearchRepository {

    private final HotelSearchJpaRepository jpaRepository;
    private final SearchEntityMapper mapper;

    public OracleSearchRepository(HotelSearchJpaRepository jpaRepository, SearchEntityMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public void save(SearchId searchId, HotelSearch search) {
        jpaRepository.save(mapper.toEntity(searchId, search));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<HotelSearch> findById(SearchId searchId) {
        return jpaRepository.findById(searchId.value()).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public long countIdentical(HotelSearch search) {
        return jpaRepository.countIdentical(
                search.hotelId(),
                search.checkIn(),
                search.checkOut(),
                mapper.serializeAges(search.ages())
        );
    }
}
