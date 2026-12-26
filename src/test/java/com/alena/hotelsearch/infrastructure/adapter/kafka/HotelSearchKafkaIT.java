package com.alena.hotelsearch.infrastructure.adapter.kafka;

import com.alena.hotelsearch.SharedContainers;
import com.alena.hotelsearch.TestData;
import com.alena.hotelsearch.infrastructure.adapter.in.rest.RestApi;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.producer.ProducerConfig;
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
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.oracle.OracleContainer;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext
@EmbeddedKafka(
        partitions = 3,
        topics = {TestData.KAFKA_TOPIC, TestData.KAFKA_DLT}
)
class HotelSearchKafkaIT {

    private static final Duration PERSIST_TIMEOUT = Duration.ofSeconds(20);
    private static final String DELETE_SEARCHES = "delete from hotel_search";
    private static final String INVALID_SEARCH_ID = "22222222-2222-2222-2222-222222222222";
    private static final byte[] POISON_PAYLOAD = "{not-json".getBytes(StandardCharsets.UTF_8);
    private static final String HAPPY_PATH_REQUEST = requestWithAges("[30, 29, 1, 3]");
    private static final String AFTER_POISON_REQUEST = requestWithAges("[41, 42]");

    @ServiceConnection
    static final OracleContainer ORACLE = SharedContainers.ORACLE;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafka;

    @Autowired
    private KafkaTemplate<Object, Object> kafkaTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @BeforeEach
    void cleanSearches() {
        jdbcTemplate.update(DELETE_SEARCHES);
    }

    @Test
    void shouldCreateSearchAndCountItAfterKafkaRoundTrip() throws Exception {
        String searchId = postSearch(HAPPY_PATH_REQUEST);

        await().atMost(PERSIST_TIMEOUT).untilAsserted(() ->
                mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, searchId))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.searchId").value(searchId))
                        .andExpect(jsonPath("$.count").value(1))
                        .andExpect(jsonPath("$.search.hotelId").value(TestData.HOTEL_ID))
        );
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

        await().atMost(PERSIST_TIMEOUT).untilAsserted(() ->
                assertThat(deadLetterKeys()).contains(INVALID_SEARCH_ID)
        );
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, INVALID_SEARCH_ID))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldMovePoisonJsonToDeadLetterAndKeepConsuming() throws Exception {
        publishPoisonJson();

        await().atMost(PERSIST_TIMEOUT).untilAsserted(() ->
                assertThat(deadLetterPayloads())
                        .anySatisfy(payload -> assertThat(payload).isEqualTo(POISON_PAYLOAD))
        );

        String searchId = postSearch(AFTER_POISON_REQUEST);
        await().atMost(PERSIST_TIMEOUT).untilAsserted(() ->
                mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, searchId))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.count").value(1))
        );
    }

    private static String requestWithAges(String agesJson) {
        return """
                {
                  "hotelId": "%s",
                  "checkIn": "%s",
                  "checkOut": "%s",
                  "ages": %s
                }
                """.formatted(TestData.HOTEL_ID, TestData.CHECK_IN_API, TestData.CHECK_OUT_API, agesJson);
    }

    private String postSearch(String payload) throws Exception {
        MvcResult created = mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").isNotEmpty())
                .andReturn();
        JsonNode body = jsonMapper.readTree(created.getResponse().getContentAsString());
        return body.get("searchId").asString();
    }

    private void publishPoisonJson() {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafka);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, ByteArraySerializer.class);
        DefaultKafkaProducerFactory<String, byte[]> producerFactory = new DefaultKafkaProducerFactory<>(producerProps);
        try {
            KafkaTemplate<String, byte[]> template = new KafkaTemplate<>(producerFactory);
            template.send(TestData.KAFKA_TOPIC, "poison", POISON_PAYLOAD).join();
        } finally {
            producerFactory.destroy();
        }
    }

    private ConsumerRecords<String, byte[]> deadLetterRecords() {
        Map<String, Object> consumerProps = KafkaTestUtils.consumerProps(
                embeddedKafka,
                "dlt-reader-%d".formatted(System.nanoTime()),
                true
        );
        consumerProps.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        consumerProps.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, ByteArrayDeserializer.class);
        DefaultKafkaConsumerFactory<String, byte[]> consumerFactory = new DefaultKafkaConsumerFactory<>(consumerProps);
        try (Consumer<String, byte[]> consumer = consumerFactory.createConsumer()) {
            embeddedKafka.consumeFromAnEmbeddedTopic(consumer, TestData.KAFKA_DLT);
            return KafkaTestUtils.getRecords(consumer, Duration.ofSeconds(5));
        }
    }

    private List<byte[]> deadLetterPayloads() {
        ConsumerRecords<String, byte[]> records = deadLetterRecords();
        List<byte[]> payloads = new ArrayList<>();
        for (ConsumerRecord<String, byte[]> record : records) {
            payloads.add(record.value());
        }
        return payloads;
    }

    private List<String> deadLetterKeys() {
        ConsumerRecords<String, byte[]> records = deadLetterRecords();
        List<String> keys = new ArrayList<>();
        for (ConsumerRecord<String, byte[]> record : records) {
            keys.add(record.key());
        }
        return keys;
    }
}
