package com.alena.hotelsearch.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Hotel Search API",
        version = "1.0.0",
        description = "Creates hotel availability searches and counts identical ones."
))
public class OpenApiConfig {
}
