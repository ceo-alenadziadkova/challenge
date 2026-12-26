package com.alena.hotelsearch;

import com.alena.hotelsearch.infrastructure.adapter.in.rest.RestApi;
import com.alena.hotelsearch.infrastructure.adapter.in.rest.RestExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.oracle.OracleContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.kafka.bootstrap-servers=localhost:1",
        "spring.kafka.listener.auto-startup=false",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.producer.properties.max.block.ms=1000",
        "spring.kafka.producer.properties.request.timeout.ms=1000",
        "spring.kafka.producer.properties.delivery.timeout.ms=1500",
        "hotel-search.kafka.send-timeout=2s"
})
@AutoConfigureMockMvc
class HotelSearchApplicationIT {

    @ServiceConnection
    static final OracleContainer ORACLE = SharedContainers.ORACLE;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldStartAndKeepRestContractWithoutBroker() throws Exception {
        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, TestData.SEARCH_ID))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_NOT_FOUND));

        mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.title").value(RestExceptionHandler.TITLE_PUBLISH_FAILED));
    }
}
