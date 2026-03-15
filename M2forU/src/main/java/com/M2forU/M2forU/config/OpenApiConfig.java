package com.M2forU.M2forU.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("M2forU API")
                        .version("1.0")
                        .description("Dokumentacja backendu dla aplikacji do wynajmu mieszkań"));
    }
}