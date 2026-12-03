package com.example.demo.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

/**
 * API title and version shown in Swagger UI and in the published OpenAPI spec.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskApi() {
        return new OpenAPI().info(new Info()
                .title("Task API")
                .version("v1")
                .description("A small Spring Boot 4 / Java 21 REST API for managing tasks."));
    }
}
