package com.alena.hotelsearch.infrastructure.adapter.out.persistence;

import com.alena.hotelsearch.SharedContainers;
import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.domain.model.HotelSearch;
import com.alena.hotelsearch.domain.model.SearchId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.oracle.OracleContainer;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE;

@DataJpaTest
@AutoConfigureTestDatabase(replace = NONE)
@ImportAutoConfiguration(FlywayAutoConfiguration.class)
@Import({OracleSearchRepository.class, SearchEntityMapper.class})
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class OracleSearchRepositoryIT {

    private static final String DELETE_SEARCHES = "delete from hotel_search";
    private static final String COUNT_BY_ID = "select count(*) from hotel_search where search_id = ?";
    private static final String FIRST_ID = "aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa";
    private static final String SECOND_ID = "bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb";
    private static final String OTHER_ORDER_ID = "cccccccc-cccc-cccc-cccc-cccccccccccc";
    private static final String DUPLICATE_ID = "dddddddd-dddd-dddd-dddd-dddddddddddd";
    private static final String UNICODE_ID = "eeeeeeee-eeee-eeee-eeee-eeeeeeeeeeee";
    private static final String UNICODE_HOTEL_ID = "ñ".repeat(HotelSearch.HOTEL_ID_MAX_LENGTH);

    @ServiceConnection
    static final OracleContainer ORACLE = SharedContainers.ORACLE;

    @Autowired
    private OracleSearchRepository repository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void cleanSearches() {
        jdbcTemplate.update(DELETE_SEARCHES);
    }

    @Test
    void shouldSaveFindAndCountIdenticalSearches() {
        SearchId firstId = new SearchId(FIRST_ID);
        SearchId secondId = new SearchId(SECOND_ID);
        SearchId otherOrderId = new SearchId(OTHER_ORDER_ID);
        HotelSearch search = TestData.validSearch();
        HotelSearch otherOrder = TestData.searchWithAges(TestData.AGES_OTHER_ORDER);

        repository.save(firstId, search);
        repository.save(secondId, search);
        repository.save(otherOrderId, otherOrder);

        Optional<HotelSearch> loaded = repository.findById(firstId);
        assertAll(
                () -> assertThat(loaded).contains(search),
                () -> assertThat(repository.countIdentical(search)).isEqualTo(2L),
                () -> assertThat(repository.countIdentical(otherOrder)).isEqualTo(1L)
        );
    }

    @Test
    void shouldStoreHotelIdWithSixtyFourUnicodeCharacters() {
        SearchId searchId = new SearchId(UNICODE_ID);
        HotelSearch search = new HotelSearch(
                UNICODE_HOTEL_ID,
                TestData.CHECK_IN,
                TestData.CHECK_OUT,
                TestData.AGES
        );

        repository.save(searchId, search);

        assertThat(repository.findById(searchId)).contains(search);
    }

    @Test
    void shouldIgnoreDuplicateSearchId() {
        SearchId searchId = new SearchId(DUPLICATE_ID);
        repository.save(searchId, TestData.validSearch());
        repository.save(searchId, TestData.validSearch());

        Integer rows = jdbcTemplate.queryForObject(COUNT_BY_ID, Integer.class, DUPLICATE_ID);
        assertAll(
                () -> assertThat(repository.findById(searchId)).contains(TestData.validSearch()),
                () -> assertThat(rows).isEqualTo(1),
                () -> assertThat(repository.countIdentical(TestData.validSearch())).isEqualTo(1L)
        );
    }
}
