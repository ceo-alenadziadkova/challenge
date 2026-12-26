package com.alena.hotelsearch.infrastructure.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.info.BuildProperties;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

class OpenApiConfigTest {

    @Test
    void shouldExposeApiMetadataFromBuildProperties() {
        Properties properties = new Properties();
        properties.setProperty("version", "1.0.0");
        OpenApiConfig config = new OpenApiConfig(new BuildProperties(properties));

        assertAll(
                () -> assertThat(config.hotelSearchOpenApi().getInfo().getTitle()).isEqualTo(OpenApiConfig.TITLE),
                () -> assertThat(config.hotelSearchOpenApi().getInfo().getVersion()).isEqualTo("1.0.0")
        );
    }
}
