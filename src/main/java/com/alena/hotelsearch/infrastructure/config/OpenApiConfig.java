package com.alena.hotelsearch.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    static final String TITLE = "Hotel Search API";
    static final String DESCRIPTION = "Creates hotel availability searches and counts identical ones.";

    private final BuildProperties buildProperties;

    public OpenApiConfig(BuildProperties buildProperties) {
        this.buildProperties = buildProperties;
    }

    @Bean
    OpenAPI hotelSearchOpenApi() {
        return new OpenAPI().info(new Info()
                .title(TITLE)
                .version(buildProperties.getVersion())
                .description(DESCRIPTION));
    }
}
