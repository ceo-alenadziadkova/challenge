package com.alena.hotelsearch.e2e;

import com.alena.hotelsearch.SharedContainers;
import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.infrastructure.adapter.in.rest.RestApi;
import com.alena.hotelsearch.infrastructure.adapter.kafka.SearchMessage;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.ByteArrayDeserializer;
import org.apache.kafka.common.serialization.ByteArraySerializer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.oracle.OracleContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HotelSearchApplicationIT {

    private static final String DELETE_SEARCHES = "delete from hotel_search";
    private static final String COUNT_SEARCHES = "select count(*) from hotel_search";
    private static final String UNKNOWN_SEARCH_ID = "00000000-0000-0000-0000-000000000000";
    private static final String INVALID_SEARCH_ID = "22222222-2222-2222-2222-222222222222";
    private static final String POISON_KEY = "poison";
    private static final byte[] POISON_PAYLOAD = "{not-json".getBytes(StandardCharsets.UTF_8);
    private static final int PARALLEL_REQUESTS = 100;
    private static final Duration PERSIST_TIMEOUT = Duration.ofSeconds(30);

    @ServiceConnection
    static final OracleContainer ORACLE = SharedContainers.ORACLE;

    @ServiceConnection
    static final KafkaContainer KAFKA = SharedContainers.KAFKA;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private KafkaTemplate<Object, Object> kafkaTemplate;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @BeforeEach
    void cleanSearches() {
        jdbcTemplate.update(DELETE_SEARCHES);
    }

    @Test
    void shouldCountIdenticalSearchesAndIgnoreDifferentAgeOrder() throws Exception {
        String firstId = postSearch(TestData.VALID_REQUEST);
        postSearch(TestData.VALID_REQUEST);
        postSearch(TestData.VALID_REQUEST);
        postSearch(TestData.REQUEST_OTHER_AGE_ORDER);

        awaitStoredSearches(4);

        MvcResult result = mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, firstId))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode body = jsonMapper.readTree(result.getResponse().getContentAsString());
        assertAll(
                () -> assertThat(body.get("searchId").asString()).isEqualTo(firstId),
                () -> assertThat(body.get("count").asLong()).isEqualTo(3L),
                () -> assertThat(body.get("search").get("ages").get(0).asInt()).isEqualTo(TestData.AGES.getFirst()),
                () -> assertThat(body.get("search").get("checkIn").asString()).isEqualTo(TestData.CHECK_IN_API)
        );
    }

    @Test
    void shouldReturn404ForUnknownSearchAnd200AfterConsumerPersists() throws Exception {
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, UNKNOWN_SEARCH_ID))
                .andExpect(status().isNotFound());

        String searchId = postSearch(TestData.VALID_REQUEST);

        awaitStoredSearches(1);
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, searchId))
                .andExpect(status().isOk());
    }

    @Test
    void shouldCreateUniqueIdsForParallelPosts() throws Exception {
        List<Future<String>> futures = new ArrayList<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < PARALLEL_REQUESTS; i++) {
                futures.add(executor.submit(() -> postSearch(TestData.VALID_REQUEST)));
            }
            Set<String> ids = new HashSet<>();
            for (Future<String> future : futures) {
                ids.add(future.get());
            }
            assertThat(ids).hasSize(PARALLEL_REQUESTS);

            awaitStoredSearches(PARALLEL_REQUESTS);
        }
    }

    @Test
    void shouldSendInvalidSearchToDeadLetterWithoutPersisting() throws Exception {
        SearchMessage invalid = new SearchMessage(
                INVALID_SEARCH_ID,
                TestData.HOTEL_ID,
                TestData.CHECK_IN,
                TestData.CHECK_OUT,
                List.of()
        );
        kafkaTemplate.send(TestData.KAFKA_TOPIC, INVALID_SEARCH_ID, invalid).get();

        awaitDeadLetter(INVALID_SEARCH_ID);
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, INVALID_SEARCH_ID))
                .andExpect(status().isNotFound());
        assertThat(jdbcTemplate.queryForObject(COUNT_SEARCHES, Integer.class)).isZero();
    }

    @Test
    void shouldMovePoisonJsonToDeadLetterAndKeepConsuming() throws Exception {
        publishPoisonJson();

        awaitDeadLetter(POISON_KEY);

        String searchId = postSearch(TestData.request(List.of(41, 42)));
        awaitStoredSearches(1);
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, searchId))
                .andExpect(status().isOk());
    }

    private void awaitStoredSearches(int expected) {
        await().atMost(PERSIST_TIMEOUT).untilAsserted(() ->
                assertThat(jdbcTemplate.queryForObject(COUNT_SEARCHES, Integer.class)).isEqualTo(expected)
        );
    }

    private String postSearch(String payload) throws Exception {
        MvcResult result = mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andReturn();
        return jsonMapper.readTree(result.getResponse().getContentAsString()).get("searchId").asString();
    }

    private void publishPoisonJson() throws Exception {
        Properties producerProps = new Properties();
        producerProps.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        producerProps.put(ProducerConfig.ACKS_CONFIG, "all");
        try (KafkaProducer<String, byte[]> producer = new KafkaProducer<>(
                producerProps,
                new StringSerializer(),
                new ByteArraySerializer()
        )) {
            producer.send(new ProducerRecord<>(TestData.KAFKA_TOPIC, POISON_KEY, POISON_PAYLOAD)).get();
        }
    }

    private void awaitDeadLetter(String key) {
        Set<String> keys = new HashSet<>();
        try (KafkaConsumer<String, byte[]> consumer = deadLetterConsumer()) {
            await().atMost(PERSIST_TIMEOUT).untilAsserted(() -> {
                consumer.poll(Duration.ofMillis(200)).forEach(message -> keys.add(message.key()));
                assertThat(keys).contains(key);
            });
        }
    }

    private KafkaConsumer<String, byte[]> deadLetterConsumer() {
        Properties consumerProps = new Properties();
        consumerProps.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers());
        consumerProps.put(ConsumerConfig.GROUP_ID_CONFIG, "dlt-reader-%d".formatted(System.nanoTime()));
        consumerProps.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        consumerProps.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        KafkaConsumer<String, byte[]> consumer = new KafkaConsumer<>(
                consumerProps,
                new StringDeserializer(),
                new ByteArrayDeserializer()
        );
        consumer.subscribe(List.of(TestData.KAFKA_DLT));
        return consumer;
    }
}
