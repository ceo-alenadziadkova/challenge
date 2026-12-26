package com.alena.hotelsearch;

import com.alena.hotelsearch.infrastructure.adapter.in.rest.RestApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class HotelSearchApplicationTest {

    @Autowired
    private MockMvc mockMvc;

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void shouldStartAndServeSearchThenCount() throws Exception {
        MvcResult created = mockMvc.perform(post(RestApi.SEARCH_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(TestData.VALID_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").isNotEmpty())
                .andReturn();

        JsonNode body = jsonMapper.readTree(created.getResponse().getContentAsString());
        String searchId = body.get("searchId").asString();

        mockMvc.perform(get(RestApi.COUNT_PATH).param(RestApi.SEARCH_ID_PARAM, searchId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.searchId").value(searchId))
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.search.hotelId").value(TestData.HOTEL_ID));

        assertThat(searchId).isNotBlank();
    }
}
